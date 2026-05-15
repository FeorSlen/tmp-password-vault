package app.domain

import java.time.LocalDateTime
import java.util.UUID

case class Password(
  id:        UUID,
  name:      String,
  url:       Option[String],
  username:  Option[String],
  password:  String,
  createdAt: LocalDateTime
)
