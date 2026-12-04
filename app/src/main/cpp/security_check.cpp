#include "security_check.h"
#include "syscall_compat.h"

#include <pthread.h>
#include <stdio.h>
#include <signal.h>
#include <android/log.h>
#include <time.h>

// 诊断日志：进程被安全检查杀死前，先在 logcat 留下死因（tag: LUMIN_SEC），
// 否则 SIGKILL 静默杀进程时没有任何线索可查。
#define SEC_LOGI(...) __android_log_print(ANDROID_LOG_INFO, "LUMIN_SEC", __VA_ARGS__)

// 死因落盘：SIGKILL 杀进程后 logcat 可能来不及看，写文件兜底。
// 路径为 APP 专属外部目录（无需存储权限），系统文件管理器可直接打开：
//   Android/data/top.mizhoubaobei.womenhealth/files/lumin_sec.log
static void sec_log_file(const char* text) {
    FILE* f = fopen("/storage/emulated/0/Android/data/top.mizhoubaobei.womenhealth/files/lumin_sec.log", "a");
    if (f) {
        fprintf(f, "%ld %s\n", (long)time(NULL), text);
        fclose(f);
    }
}

static volatile bool g_is_compromised = false;

static void flag_compromised(const char* reason) {
    SEC_LOGI("environment flagged compromised: %s", reason);
    sec_log_file(reason);
    g_is_compromised = true;
}

// 检查关键函数首指令是否被 Inline Hook 框架 (Dobby / Frida Gum / Substrate / ShadowHook) 篡改
__attribute__((always_inline)) static inline bool check_inline_hook_prologue(const void* func_addr) {
#if defined(__aarch64__)
    if (!func_addr) return false;
    const uint32_t* insn = reinterpret_cast<const uint32_t*>(func_addr);
    uint32_t first = insn[0];
    uint32_t second = insn[1];
    // 检测常见 ARM64 Inline Hook 跳板指令:
    // 1. B <offset> (无条件跳转: 0x14000000 ~ 0x17ffffff)
    if ((first & 0xFC000000u) == 0x14000000u) {
        return true;
    }
    // 2. LDR X16/X17, #8 (0x58000050 / 0x58000051) + BR X16/X17 (0xd61f0200 / 0xd61f0220)
    if ((first == 0x58000050u || first == 0x58000051u) &&
        (second == 0xd61f0200u || second == 0xd61f0220u)) {
        return true;
    }
    // 3. ADRP X16/X17 + BR X16/X17 跳板或 BRK 断点指令 (0xd4200000)
    if ((first & 0xFFE0001Fu) == 0xd4200000u) {
        return true;
    }
#elif defined(__x86_64__) || defined(__i386__)
    if (!func_addr) return false;
    const uint8_t* bytes = reinterpret_cast<const uint8_t*>(func_addr);
    // 检测 x86 JMP rel32 (0xE9), INT3 断点 (0xCC), FF 25 间接跳转
    if (bytes[0] == 0xE9 || bytes[0] == 0xCC || (bytes[0] == 0xFF && bytes[1] == 0x25)) {
        return true;
    }
#endif
    return false;
}

bool is_environment_compromised() {
    return g_is_compromised;
}

void force_terminate_if_compromised() {
    if (g_is_compromised) {
        SEC_LOGI("terminating process now (SIGKILL)");
        sys_kill(sys_getpid(), SIGKILL);
        sys_exit_group(0);
    }
}

void check_environment() {
    // 0. 检查 libc 核心系统调用桩函数及自身函数是否被挂载 Inline Hook 跳板
    if (check_inline_hook_prologue((const void*)&check_environment) ||
        check_inline_hook_prologue((const void*)&access) ||
        check_inline_hook_prologue((const void*)&fopen) ||
        check_inline_hook_prologue((const void*)&getpid) ||
        check_inline_hook_prologue((const void*)&kill)) {
        flag_compromised("inline hook prologue detected");
        return;
    }

    // 1. 通过内联汇编 __NR_faccessat 直接检测 Root、Magisk、KernelSU、APatch 特征路径
    const char* paths[] = {
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su",
        "/su/bin/su",
        "/sbin/.magisk/",
        "/data/adb/magisk",
        "/data/adb/magisk.img",
        "/data/adb/ksu",
        "/data/adb/ap"
    };
    for (size_t i = 0; i < sizeof(paths) / sizeof(paths[0]); i++) {
        if (sys_faccessat(paths[i], F_OK) == 0) {
            flag_compromised("root path detected");
            return;
        }
    }

    // 2. 通过内联汇编 __NR_faccessat 检测模拟器特征管道
    const char* emu_paths[] = {
        "/system/bin/qemu-props",
        "/dev/socket/qemud",
        "/dev/qemu_pipe"
    };
    for (size_t i = 0; i < sizeof(emu_paths) / sizeof(emu_paths[0]); i++) {
        if (sys_faccessat(emu_paths[i], F_OK) == 0) {
            flag_compromised("emulator pipe detected");
            return;
        }
    }

    // 3. 通过内联汇编 __NR_openat + __NR_read 直接读取 /proc/self/status 检测调试器 TracerPid
    long status_fd = sys_openat("/proc/self/status", O_RDONLY | O_CLOEXEC, 0);
    if (status_fd >= 0) {
        char buf[2048];
        long n = sys_read((int)status_fd, buf, sizeof(buf) - 1);
        sys_close((int)status_fd);
        if (n > 0) {
            buf[n] = '\0';
            long line_start = 0;
            for (long i = 0; i < n; i++) {
                if (buf[i] == '\n' || i == n - 1) {
                    const char* line = &buf[line_start];
                    size_t line_len = (size_t)(i - line_start);
                    if (line_len >= 10 && raw_strncmp(line, "TracerPid:", 10) == 0) {
                        int tracerPid = raw_atoi(line + 10);
                        if (tracerPid != 0) {
                            flag_compromised("debugger (TracerPid) detected");
                            return;
                        }
                        break;
                    }
                    line_start = i + 1;
                }
            }
        }
    }

    // 4. 通过内联汇编 __NR_openat + __NR_read 扫描 /proc/self/maps 内存映射表
    //    防任何 Hook 框架（Frida / Xposed / LSPosed / EdXposed / Substrate / Dobby / SandHook / Pine / Zygisk）
    long maps_fd = sys_openat("/proc/self/maps", O_RDONLY | O_CLOEXEC, 0);
    if (maps_fd >= 0) {
        char chunk[4096];
        char carry[256];
        size_t carry_len = 0;
        const char* hook_keywords[] = {
            "frida",
            "gum-js-loop",
            "gmain",
            "xposed",
            "edxposed",
            "lsposed",
            "substrate",
            "dobby",
            "sandhook",
            "whale",
            "pine",
            "riru",
            "zygisk",
            "shamiko",
            "libdexposed"
        };

        while (true) {
            long bytes_read = sys_read((int)maps_fd, chunk + carry_len, sizeof(chunk) - carry_len - 1);
            if (bytes_read <= 0) break;

            size_t total = carry_len + (size_t)bytes_read;
            chunk[total] = '\0';

            size_t line_start = 0;
            for (size_t i = 0; i < total; i++) {
                if (chunk[i] == '\n') {
                    const char* line = &chunk[line_start];
                    size_t line_len = i - line_start;
                    for (size_t k = 0; k < sizeof(hook_keywords) / sizeof(hook_keywords[0]); k++) {
                        if (raw_contains_ci(line, line_len, hook_keywords[k])) {
                            sys_close((int)maps_fd);
                            flag_compromised("hook framework keyword in maps");
                            return;
                        }
                    }
                    line_start = i + 1;
                }
            }

            carry_len = total - line_start;
            if (carry_len >= sizeof(carry)) {
                carry_len = sizeof(carry) - 1;
            }
            for (size_t j = 0; j < carry_len; j++) {
                chunk[j] = chunk[total - carry_len + j];
            }
        }
        sys_close((int)maps_fd);
    }

    // 5. 通过内联汇编读取 /proc/self/mountinfo 检测 Magisk / KernelSU / OverlayFS 挂载痕迹
    long mount_fd = sys_openat("/proc/self/mountinfo", O_RDONLY | O_CLOEXEC, 0);
    if (mount_fd >= 0) {
        char buf[4096];
        long n = sys_read((int)mount_fd, buf, sizeof(buf) - 1);
        sys_close((int)mount_fd);
        if (n > 0) {
            buf[n] = '\0';
            if (raw_contains_ci(buf, (size_t)n, "magisk") ||
                raw_contains_ci(buf, (size_t)n, "kernelsu") ||
                raw_contains_ci(buf, (size_t)n, "apatch")) {
                flag_compromised("root mount traces in mountinfo");
                return;
            }
        }
    }
}

static void* security_monitor_loop(void* /* arg */) {
    while (true) {
        check_environment();
        force_terminate_if_compromised();
        sys_nanosleep(3); // 直接走 __NR_nanosleep 系统调用，防 sleep 被 Hook 挂起
    }
    return nullptr;
}

void start_security_monitor() {
    pthread_t tid;
    if (pthread_create(&tid, nullptr, security_monitor_loop, nullptr) == 0) {
        pthread_detach(tid);
    }
}
