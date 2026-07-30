package com.example.config

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class DslQueryApplication

fun main(args: Array<String>) {
    runApplication<DslQueryApplication>(*args)
}
