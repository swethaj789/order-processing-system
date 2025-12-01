package com.orderprocessing

import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.model.StatusCodes
import scala.concurrent.ExecutionContextExecutor
import scala.io.StdIn

object Main extends App {
  
  implicit val system: ActorSystem[Nothing] = 
    ActorSystem(Behaviors.empty, "order-processing-system")
  implicit val executionContext: ExecutionContextExecutor = system.executionContext
  
  val route = 
    path("health") {
      get {
        complete(StatusCodes.OK -> "✅ Order Processing System is UP!")
      }
    } ~
    path("hello") {
      get {
        complete("👋 Hello Naveena! Your 25 LPA project is coming alive! 🚀")
      }
    }
  
  val bindingFuture = Http().newServerAt("0.0.0.0", 8080).bind(route)
  
  bindingFuture.foreach { binding =>
    println(s"""
    |========================================
    |✅ Server online at http://localhost:8080/
    |📊 Health check: http://localhost:8080/health
    |👋 Hello endpoint: http://localhost:8080/hello
    |========================================
    |Press RETURN to stop...
    |""".stripMargin)
  }
  
  StdIn.readLine()
  
  bindingFuture
    .flatMap(_.unbind())
    .onComplete(_ => system.terminate())
}
