CREATE TABLE note_categories -- Table for n-n (categories-notes)
(
    note_id     uuid not null references notes (id) ON DELETE CASCADE,
    category_id uuid not null references categories (id) ON DELETE CASCADE,
    PRIMARY KEY (note_id, category_id)
)