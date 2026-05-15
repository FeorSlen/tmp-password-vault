package app.http.dto

import app.domain.Password
import io.circe.Codec
import java.time.LocalDateTime
import java.util.UUID

// Пароль в ответе не возвращаем — только метаданные
case class PasswordResponse(
  id:        UUID,
  name:      String,
  url:       Option[String],
  username:  Option[String],
  createdAt: LocalDateTime
) derives Codec.AsObject

object PasswordResponse:
  def from(p: Password): PasswordResponse =
    PasswordResponse(p.id, p.name, p.url, p.username, p.createdAt)
