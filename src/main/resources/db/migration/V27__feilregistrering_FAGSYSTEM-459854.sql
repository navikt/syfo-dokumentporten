UPDATE document
SET delete_performed = now(),
    updated = now()
WHERE document_id = 'a1fbc2dd-318c-47d1-820f-88e959d5588b'
  AND delete_performed IS NULL;
