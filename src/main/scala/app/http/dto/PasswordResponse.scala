package app.http.dto

import app.domain.ModelPassword
import io.circe.Codec
import java.time.LocalDateTime
import java.util.UUID

case class PasswordResponse(
  id:           UUID,
  passwordName: String,
  login:        String,
  password:     String,
  comment:      Option[String],
  isActive:     Boolean,
  createdAt:    LocalDateTime
) derives Codec.AsObject

object PasswordResponse:
  def from(p: ModelPassword): PasswordResponse =
    PasswordResponse(p.id, p.passwordName, p.login, p.password, p.comment, p.isActive, p.createdAt)
