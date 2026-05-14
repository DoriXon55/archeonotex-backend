package com.archeonotex.category.models

import com.archeonotex.note.Note
import jakarta.persistence.*
import java.io.Serializable
import java.util.UUID

@Entity
@Table(name = "note_categories")
class NoteCategory(
    @EmbeddedId
    val id: NoteCategoryId,

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("noteId")
    @JoinColumn(name = "note_id")
    var note: Note,

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id")
    var category: Category
)

@Embeddable
data class NoteCategoryId(
    @Column(name = "note_id")
    val noteId: UUID,

    @Column(name = "category_id")
    val categoryId: UUID
) : Serializable