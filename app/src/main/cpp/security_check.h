#pragma once

// ---------------------------------------------------------
// Anti-Hook, Anti-Debug & Environment Integrity Monitor
// ---------------------------------------------------------

void check_environment();
bool is_environment_compromised();
void force_terminate_if_compromised();
void start_security_monitor();
