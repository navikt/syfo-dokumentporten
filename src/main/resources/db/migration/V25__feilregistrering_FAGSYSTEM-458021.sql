UPDATE document
SET delete_performed = now(),
    updated = now()
WHERE document_id IN ('9c6e676b-7155-4d72-8413-28816778d8b9')
  AND delete_performed IS NULL;
