package app.csv

import app.http.dto.CreatePasswordRequest
import app.service.PasswordService
import cats.effect.IO
import cats.syntax.all.*

object CsvImporter:

  // Формат: passwordName,login,password,comment  (заголовок обязателен, comment необязателен)
  def run(path: String, service: PasswordService[IO]): IO[Unit] =
    IO(scala.io.Source.fromFile(path)).bracket { source =>
      val lines = source.getLines().toList

      if lines.isEmpty then
        IO.raiseError(new RuntimeException(s"CSV файл пуст: $path"))
      else
        val rows = lines.drop(1).zipWithIndex.filterNot(_._1.isBlank)
        rows.traverse_ { (line, idx) =>
          parseLine(line) match
            case Right(req) => service.create(req).void
            case Left(err)  => IO.raiseError(new RuntimeException(s"CSV строка ${idx + 2}: $err"))
        }
    }(source => IO(source.close()))

  private def parseLine(line: String): Either[String, CreatePasswordRequest] =
    line.split(",", 4).toList match
      case name :: login :: password :: rest
          if name.trim.nonEmpty && login.trim.nonEmpty && password.trim.nonEmpty =>
        Right(CreatePasswordRequest(
          passwordName = name.trim,
          login        = login.trim,
          password     = password.trim,
          comment      = rest.headOption.map(_.trim).filter(_.nonEmpty)
        ))
      case _ =>
        Left(s"ожидается: passwordName,login,password[,comment] — получено: '$line'")
