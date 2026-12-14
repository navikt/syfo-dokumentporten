package no.nav.syfo.document.api.v1.dto

import document
import identWithInvalidControlDigit
import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.time.LocalDate

class DocumentTest :
    DescribeSpec({

        describe("toDialogEntity") {
            it("should create title and summary from fullName and the birth date in the ident") {
                // Arrange
                val document = document().copy(
                    fullName = "Test Person",
                    fnr = identWithInvalidControlDigit("020390", "123"),
                    birthDate = null,
                )
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                assertSoftly(dialog) {
                    title shouldBe "Sykefraværsoppfølging for Test Person (f. 02.03.1990)"
                    summary shouldBe """
                    Her finner du alle dialogmøtebrev fra Nav og oppfølgingsplaner utarbeidet av nærmeste leder for Test Person.
                    Innholdet er tilgjengelig i 4 måneder fra delingsdatoen. 
                    """.trimIndent()
                }
            }

            it("should not store the birth date read from the ident, so a birth date from PDL can replace it") {
                // Arrange
                val document = document().copy(
                    fnr = identWithInvalidControlDigit("020390", "123"),
                    birthDate = null,
                )
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                dialog.birthDate shouldBe null
            }

            it("should name an unnamed employee 'en ansatt' and never show the ident") {
                // Arrange
                val document = document().copy(
                    fullName = null,
                    fnr = identWithInvalidControlDigit("020390", "123"),
                    birthDate = null,
                )
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                assertSoftly(dialog) {
                    title shouldBe "Sykefraværsoppfølging for en ansatt (f. 02.03.1990)"
                    summary shouldBe """
                    Her finner du alle dialogmøtebrev fra Nav og oppfølgingsplaner utarbeidet av nærmeste leder for en ansatt.
                    Innholdet er tilgjengelig i 4 måneder fra delingsdatoen. 
                    """.trimIndent()
                }
            }

            it("should show only the name, never the ident, when the ident gives no birth date") {
                // Arrange
                val fnr = identWithInvalidControlDigit("158385", "123")
                val document = document().copy(fullName = "Kari Nordmann", fnr = fnr, birthDate = null)
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                assertSoftly(dialog) {
                    title shouldBe "Sykefraværsoppfølging for Kari Nordmann"
                    summary shouldNotContain fnr
                    birthDate shouldBe null
                }
            }

            it("should prefer the given birth date over the one in the ident") {
                // Arrange
                val document = document().copy(
                    fullName = "Test Person",
                    fnr = identWithInvalidControlDigit("420390", "123"),
                    birthDate = LocalDate.parse("2000-12-31"),
                )
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                assertSoftly(dialog) {
                    title shouldBe "Sykefraværsoppfølging for Test Person (f. 31.12.2000)"
                    birthDate shouldBe LocalDate.parse("2000-12-31")
                }
            }

            it("should set correct orgNumber and fnr") {
                // Arrange
                val document = document()
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                assertSoftly(dialog) {
                    orgNumber shouldBe document.orgNumber
                    fnr shouldBe document.fnr
                }
            }
        }
    })
