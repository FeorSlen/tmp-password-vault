package app.repository

import app.domain.Password
import app.http.dto.CreatePasswordRequest
import java.util.UUID

// Интерфейс слоя данных — сервис зависит только от трейта, не от реализации
trait PasswordRepository[F[_]]:
  def findAll: F[List[Password]]
  def findById(id: UUID): F[Option[Password]]
  def create(req: CreatePasswordRequest): F[Password]
  def update(id: UUID, req: CreatePasswordRequest): F[Option[Password]]
  def delete(id: UUID): F[Boolean]
