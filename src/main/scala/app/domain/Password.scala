package app.domain

import java.time.LocalDateTime
import java.util.UUID


case class ModelPassword(
  id:           UUID,
  passwordName: String,
  login:        String,
  password:     String,
  comment:      Option[String],
  isActive:     Boolean,
  createdAt:    LocalDateTime
)
