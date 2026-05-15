package app.http

import cats.effect.Sync
import cats.syntax.all.*
import org.http4s.*
import org.http4s.dsl.Http4sDsl
import org.http4s.headers.`Content-Type`

class DocsRoutes[F[_]: Sync] extends Http4sDsl[F]:

  private val swaggerHtml =
    """<!DOCTYPE html>
      |<html>
      |<head>
      |  <title>Password Vault API</title>
      |  <meta charset="utf-8">
      |  <link rel="stylesheet" href="https://unpkg.com/swagger-ui-dist@5/swagger-ui.css">
      |</head>
      |<body>
      |<div id="swagger-ui"></div>
      |<script src="https://unpkg.com/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
      |<script>
      |  SwaggerUIBundle({ url: "/docs/openapi.yaml", dom_id: "#swagger-ui", deepLinking: true })
      |</script>
      |</body>
      |</html>""".stripMargin

  private val yaml: String =
    scala.io.Source.fromInputStream(getClass.getResourceAsStream("/openapi.yaml")).mkString

  val routes: HttpRoutes[F] = HttpRoutes.of[F] {
    case GET -> Root / "docs" =>
      Ok(swaggerHtml).map(_.withContentType(`Content-Type`(MediaType.text.html)))

    case GET -> Root / "docs" / "openapi.yaml" =>
      Ok(yaml).map(_.withContentType(`Content-Type`(MediaType.text.yaml)))
  }
