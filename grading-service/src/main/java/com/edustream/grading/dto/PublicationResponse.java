package com.edustream.grading.dto;

/** Résultat de la publication : combien de notes viennent d'être rendues visibles. */
public record PublicationResponse(Long examenId, int notesPubliees) { }
