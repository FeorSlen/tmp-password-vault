package app.http.dto

import io.circe.Codec

case class CreatePasswordRequest(
  name:     String,
  url:      Option[String],
  username: Option[String],
  password: String
) derives Codec.AsObject
