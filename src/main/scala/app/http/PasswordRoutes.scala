package app.http

import app.domain.PasswordFilter
import app.http.dto.*
import app.service.PasswordService
import cats.effect.Concurrent
import cats.syntax.all.*
import io.circe.Json
import io.circe.syntax.*
import org.http4s.*
import org.http4s.circe.*
import org.http4s.circe.CirceEntityDecoder.*
import org.http4s.dsl.Http4sDsl
import org.http4s.dsl.impl.OptionalQueryParamDecoderMatcher
import org.postgresql.util.PSQLException
import java.util.UUID

//инлайновые гет парамсы хихи
object NameParam     extends OptionalQueryParamDecoderMatcher[String]("name")
object LoginParam    extends OptionalQueryParamDecoderMatcher[String]("login")
object PasswordParam extends OptionalQueryParamDecoderMatcher[String]("password")
object CommentParam  extends OptionalQueryParamDecoderMatcher[String]("comment")

class PasswordRoutes[F[_]: Concurrent](service: PasswordService[F]) extends Http4sDsl[F]:

  val routes: HttpRoutes[F] = HttpRoutes.of[F] {

    // GET /passwords?name=...&login=...&password=...&comment=...
    case GET -> Root / "passwords" :? NameParam(name) +& LoginParam(login) +& PasswordParam(password) +& CommentParam(comment) =>
      service
        .getAll(PasswordFilter(name, login, password, comment))
        .flatMap(list => Ok(list.map(PasswordResponse.from).asJson))

    // GET /passwords/history
    case GET -> Root / "passwords" / "history" =>
      service.getHistory.flatMap(list => Ok(list.map(PasswordResponse.from).asJson))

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

    // PUT /passwords/:id   body: UpdatePasswordRequest  (все поля необязательны — PATCH-семантика)
    case req @ PUT -> Root / "passwords" / UUIDVar(id) =>
      req.as[UpdatePasswordRequest].flatMap { body =>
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
