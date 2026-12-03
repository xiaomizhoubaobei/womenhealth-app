#pragma once

#include <unistd.h>
#include <sys/types.h>
#include <sys/syscall.h>
#include <fcntl.h>
#include <time.h>
#include <stddef.h>
#include <stdint.h>

#ifndef AT_FDCWD
#define AT_FDCWD -100
#endif

// ---------------------------------------------------------
// Raw Inline Assembly Syscall Layer & Zero-Libc Helpers
// 直接通过内联汇编触发内核态软中断 (svc #0 / syscall / int $0x80)
// 彻底绕过 libc.so 导出函数、PLT/GOT 表及 Frida/Dobby/Xposed 等 Inline Hook 框架
// ---------------------------------------------------------

__attribute__((always_inline)) static inline long raw_syscall4(long nr, long a0, long a1, long a2, long a3) {
#if defined(__aarch64__)
    register long x8 __asm__("x8") = nr;
    register long x0 __asm__("x0") = a0;
    register long x1 __asm__("x1") = a1;
    register long x2 __asm__("x2") = a2;
    register long x3 __asm__("x3") = a3;
    __asm__ __volatile__(
        "svc #0\n"
        : "+r"(x0)
        : "r"(x8), "r"(x1), "r"(x2), "r"(x3)
        : "memory", "cc"
    );
    return x0;
#elif defined(__arm__)
    register long r0 __asm__("r0") = a0;
    register long r1 __asm__("r1") = a1;
    register long r2 __asm__("r2") = a2;
    register long r3 __asm__("r3") = a3;
    register long r12 __asm__("r12") = nr;
    __asm__ __volatile__(
        "push {r7}\n"
        "mov r7, r12\n"
        "svc #0\n"
        "pop {r7}\n"
        : "+r"(r0)
        : "r"(r12), "r"(r1), "r"(r2), "r"(r3)
        : "memory", "cc"
    );
    return r0;
#elif defined(__x86_64__)
    long ret;
    register long r10 __asm__("r10") = a3;
    __asm__ __volatile__(
        "syscall\n"
        : "=a"(ret)
        : "a"(nr), "D"(a0), "S"(a1), "d"(a2), "r"(r10)
        : "rcx", "r11", "memory", "cc"
    );
    return ret;
#elif defined(__i386__)
    long ret;
    __asm__ __volatile__(
        "int $0x80\n"
        : "=a"(ret)
        : "a"(nr), "b"(a0), "c"(a1), "d"(a2), "S"(a3)
        : "memory", "cc"
    );
    return ret;
#else
    return syscall(nr, a0, a1, a2, a3);
#endif
}

__attribute__((always_inline)) static inline long sys_faccessat(const char* pathname, int mode) {
    return raw_syscall4(__NR_faccessat, AT_FDCWD, (long)pathname, mode, 0);
}

__attribute__((always_inline)) static inline long sys_openat(const char* pathname, int flags, int mode) {
    return raw_syscall4(__NR_openat, AT_FDCWD, (long)pathname, flags, mode);
}

__attribute__((always_inline)) static inline long sys_read(int fd, void* buf, size_t count) {
    return raw_syscall4(__NR_read, fd, (long)buf, (long)count, 0);
}

__attribute__((always_inline)) static inline long sys_close(int fd) {
    return raw_syscall4(__NR_close, fd, 0, 0, 0);
}

__attribute__((always_inline)) static inline long sys_getpid() {
    return raw_syscall4(__NR_getpid, 0, 0, 0, 0);
}

__attribute__((always_inline)) static inline long sys_kill(long pid, int sig) {
    return raw_syscall4(__NR_kill, pid, sig, 0, 0);
}

__attribute__((always_inline)) static inline void sys_exit_group(int status) {
    raw_syscall4(__NR_exit_group, status, 0, 0, 0);
#if defined(__aarch64__)
    __asm__ __volatile__("brk #0");
#elif defined(__arm__)
    __asm__ __volatile__("udf #0");
#elif defined(__x86_64__) || defined(__i386__)
    __asm__ __volatile__("ud2");
#endif
}

__attribute__((always_inline)) static inline long sys_nanosleep(long seconds) {
    struct timespec req;
    req.tv_sec = seconds;
    req.tv_nsec = 0;
    return raw_syscall4(__NR_nanosleep, (long)&req, 0, 0, 0);
}

// 零 libc 依赖的内联字符串比对与搜索，防止 Hook strstr / strncmp / fopen / fgets
__attribute__((always_inline)) static inline int raw_strncmp(const char* s1, const char* s2, size_t n) {
    for (size_t i = 0; i < n; i++) {
        unsigned char c1 = (unsigned char)s1[i];
        unsigned char c2 = (unsigned char)s2[i];
        if (c1 != c2) return c1 - c2;
        if (c1 == '\0') return 0;
    }
    return 0;
}

__attribute__((always_inline)) static inline bool raw_contains_ci(const char* haystack, size_t hay_len, const char* needle) {
    if (!haystack || !needle || !needle[0]) return false;
    size_t nlen = 0;
    while (needle[nlen]) nlen++;
    if (hay_len < nlen) return false;

    for (size_t i = 0; i <= hay_len - nlen; i++) {
        size_t j = 0;
        for (; j < nlen; j++) {
            char c1 = haystack[i + j];
            char c2 = needle[j];
            if (c1 >= 'A' && c1 <= 'Z') c1 = (char)(c1 + ('a' - 'A'));
            if (c2 >= 'A' && c2 <= 'Z') c2 = (char)(c2 + ('a' - 'A'));
            if (c1 != c2) break;
        }
        if (j == nlen) return true;
    }
    return false;
}

__attribute__((always_inline)) static inline int raw_atoi(const char* str) {
    while (*str == ' ' || *str == '\t') str++;
    int res = 0;
    int sign = 1;
    if (*str == '-') {
        sign = -1;
        str++;
    }
    while (*str >= '0' && *str <= '9') {
        res = res * 10 + (*str - '0');
        str++;
    }
    return res * sign;
}
