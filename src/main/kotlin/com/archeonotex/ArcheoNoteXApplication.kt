package com.archeonotex

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

@SpringBootApplication
@EnableJpaAuditing
class ArcheoNoteXApplication

fun main(args: Array<String>) {
    runApplication<ArcheoNoteXApplication>(*args)
}
