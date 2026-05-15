package app.http.dto

import io.circe.Codec

case class CreatePasswordRequest(
  passwordName: String,
  login:        String,
  password:     String,
  comment:      Option[String] = None
) derives Codec.AsObject

case class UpdatePasswordRequest(
  passwordName: Option[String] = None,
  login:        Option[String] = None,
  password:     Option[String] = None,
  comment:      Option[String] = None
) derives Codec.AsObject
