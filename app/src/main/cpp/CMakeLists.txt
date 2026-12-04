cmake_minimum_required(VERSION 3.22.1)
project("lumin_secure")

add_library(
    ${CMAKE_PROJECT_NAME}
    SHARED
    secrets.cpp
    security_check.cpp
    crypto_utils.cpp
    key_vault.cpp
    key_frag_a.cpp
    key_frag_b.cpp
    sha256.c
)

find_library(log-lib log)
target_link_libraries(${CMAKE_PROJECT_NAME} ${log-lib})
