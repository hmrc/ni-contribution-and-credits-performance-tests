/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests

import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.time.Duration
import uk.gov.hmrc.performance.conf.ServicesConfiguration

object AuthRetriever extends ServicesConfiguration {

  private val authApiBaseUrl: String = baseUrlFor("auth-login-api")
  private val authApiUrl: String     = s"$authApiBaseUrl/application/session/login"

  private val client: HttpClient = HttpClient
    .newBuilder()
    .connectTimeout(Duration.ofSeconds(5))
    .build()

  def getAuthToken: String = {
    val payload =
      """{"clientId":"e4419866-68c3-4f4d-b747-61e074fe7fe0",
        |"authProvider":"PrivilegedApplication",
        |"applicationId":"d1a5d6cb-2b18-420d-bf3c-d7b1492389fe",
        |"applicationName":"national-insurance-contribution-and-credits-api",
        |"enrolments":[],
        |"ttl":5000}""".stripMargin

    val request = HttpRequest
      .newBuilder()
      .uri(URI.create(authApiUrl))
      .timeout(Duration.ofSeconds(5))
      .header("Content-Type", "application/json")
      .POST(HttpRequest.BodyPublishers.ofString(payload))
      .build()

    val response = client.send(
      request,
      HttpResponse.BodyHandlers.ofString()
    )

    require(
      response.statusCode() == 201,
      s"Unable to create auth token. HTTP status: ${response.statusCode()}"
    )

    response
      .headers()
      .allValues("Authorization")
      .toArray(new Array[String](0))
      .toSeq
      .flatMap(_.split(","))
      .find(_.startsWith("Bearer"))
      .get
  }

}
