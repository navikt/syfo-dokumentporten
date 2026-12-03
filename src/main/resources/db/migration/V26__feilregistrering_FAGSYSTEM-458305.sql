UPDATE document
SET delete_performed = now(),
    updated = now()
WHERE document_id IN ('84940ea6-f2dd-447d-930a-aa70901b6ab0', 'cfb6a5e6-f6df-447b-8a40-e2b980823828')
  AND delete_performed IS NULL;
