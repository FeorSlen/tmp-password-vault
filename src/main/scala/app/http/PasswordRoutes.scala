package app.http

import app.http.dto.*
import app.service.PasswordService
import cats.effect.Concurrent
import io.circe.syntax.*
import org.http4s.*
import org.http4s.circe.*
import org.http4s.circe.CirceEntityDecoder.*
import org.http4s.dsl.Http4sDsl
import java.util.UUID

class PasswordRoutes[F[_]: Concurrent](service: PasswordService[F]) extends Http4sDsl[F]:

  val routes: HttpRoutes[F] = HttpRoutes.of[F] {

    // GET /passwords
    case GET -> Root / "passwords" =>
      service.getAll.flatMap(list => Ok(list.map(PasswordResponse.from).asJson))

    // GET /passwords/:id
    case GET -> Root / "passwords" / UUIDVar(id) =>
      service.getById(id).flatMap {
        case Some(p) => Ok(PasswordResponse.from(p).asJson)
        case None    => NotFound()
      }

    // POST /passwords   body: CreatePasswordRequest
    case req @ POST -> Root / "passwords" =>
      req.as[CreatePasswordRequest].flatMap { body =>
        service.create(body).flatMap(p => Created(PasswordResponse.from(p).asJson))
      }

    // PUT /passwords/:id   body: CreatePasswordRequest
    case req @ PUT -> Root / "passwords" / UUIDVar(id) =>
      req.as[CreatePasswordRequest].flatMap { body =>
        service.update(id, body).flatMap {
          case Some(p) => Ok(PasswordResponse.from(p).asJson)
          case None    => NotFound()
        }
      }

    // DELETE /passwords/:id
    case DELETE -> Root / "passwords" / UUIDVar(id) =>
      service.delete(id).flatMap {
        case true  => NoContent()
        case false => NotFound()
      }
  }
