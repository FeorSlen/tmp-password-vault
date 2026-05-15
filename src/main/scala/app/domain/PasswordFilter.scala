package app.domain

case class PasswordFilter(
  name:     Option[String] = None,
  login:    Option[String] = None,
  password: Option[String] = None,
  comment:  Option[String] = None
)
