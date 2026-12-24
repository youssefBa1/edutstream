package com.edustream.notification.dto;

/** Corps JSON renvoyé en cas d'erreur : { "status": 400, "message": "..." } */
public record ErreurResponse(int status, String message) { }
