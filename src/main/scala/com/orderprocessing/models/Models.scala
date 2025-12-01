package com.orderprocessing.models

import spray.json._
import java.time.Instant

case class OrderId(value: String) extends AnyVal
case class UserId(value: String) extends AnyVal
case class ProductId(value: String) extends AnyVal

case class OrderItem(
  productId: ProductId,
  productName: String,
  quantity: Int,
  price: BigDecimal
)

sealed trait OrderStatus
object OrderStatus {
  case object Pending extends OrderStatus
  case object Validated extends OrderStatus
  case object Confirmed extends OrderStatus
  case object Failed extends OrderStatus
  
  def fromString(s: String): OrderStatus = s match {
    case "Pending" => Pending
    case "Validated" => Validated
    case "Confirmed" => Confirmed
    case "Failed" => Failed
    case _ => Pending
  }
}

case class Order(
  orderId: OrderId,
  userId: UserId,
  items: List[OrderItem],
  totalAmount: BigDecimal,
  status: OrderStatus,
  createdAt: Instant,
  updatedAt: Option[Instant] = None
)

sealed trait OrderEvent {
  def orderId: OrderId
  def timestamp: Instant
}

case class OrderCreated(
  orderId: OrderId,
  userId: UserId,
  items: List[OrderItem],
  totalAmount: BigDecimal,
  timestamp: Instant
) extends OrderEvent

case class OrderValidated(
  orderId: OrderId,
  timestamp: Instant
) extends OrderEvent

case class OrderConfirmed(
  orderId: OrderId,
  timestamp: Instant
) extends OrderEvent

case class OrderFailed(
  orderId: OrderId,
  reason: String,
  timestamp: Instant
) extends OrderEvent
