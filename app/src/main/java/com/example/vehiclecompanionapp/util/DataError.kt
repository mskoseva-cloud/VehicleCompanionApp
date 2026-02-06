package com.example.vehiclecompanionapp.util

sealed interface DataError : RootError {
    enum class Network : DataError {
        REQUEST_TIMEOUT,    // Network request timed out
        NO_INTERNET,        // No internet connection
        SERVER_ERROR,       // 5xx server errors
        SERIALIZATION,      // JSON parsing failed
        UNKNOWN            // Other network errors
    }

    enum class Local : DataError {
        DISK_FULL,         // Storage space issues
        NOT_FOUND,         // Requested item doesn't exist
        DATABASE_ERROR     // General DB errors
    }
}
