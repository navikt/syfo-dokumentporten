package no.nav.syfo.document.api.v1.dto

import document
import identWithInvalidControlDigit
import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

class DocumentTest :
    DescribeSpec({
        listOf(
            DialogCase(
                description = "names the employee with the birth date in the ident, without storing that date",
                fullName = "Test Person",
                fnr = identWithInvalidControlDigit("020390", "123"),
                birthDate = null,
                expectedTitle = "Sykefraværsoppfølging for Test Person (f. 02.03.1990)",
                expectedSummaryName = "Test Person",
                expectedBirthDate = null,
            ),
            DialogCase(
                description = "calls an unnamed employee 'en ansatt' instead of showing the ident",
                fullName = null,
                fnr = identWithInvalidControlDigit("020390", "123"),
                birthDate = null,
                expectedTitle = "Sykefraværsoppfølging for en ansatt (f. 02.03.1990)",
                expectedSummaryName = "en ansatt",
                expectedBirthDate = null,
            ),
            DialogCase(
                description = "shows only the name when the ident gives no birth date",
                fullName = "Kari Nordmann",
                fnr = identWithInvalidControlDigit("158385", "123"),
                birthDate = null,
                expectedTitle = "Sykefraværsoppfølging for Kari Nordmann",
                expectedSummaryName = "Kari Nordmann",
                expectedBirthDate = null,
            ),
            DialogCase(
                description = "shows neither name nor ident when both name and birth date are missing",
                fullName = null,
                fnr = identWithInvalidControlDigit("158385", "123"),
                birthDate = null,
                expectedTitle = "Sykefraværsoppfølging for en ansatt",
                expectedSummaryName = "en ansatt",
                expectedBirthDate = null,
            ),
            DialogCase(
                description = "prefers and stores the given birth date over the one in the ident",
                fullName = "Test Person",
                fnr = identWithInvalidControlDigit("420390", "123"),
                birthDate = LocalDate.of(2000, 12, 31),
                expectedTitle = "Sykefraværsoppfølging for Test Person (f. 31.12.2000)",
                expectedSummaryName = "Test Person",
                expectedBirthDate = LocalDate.of(2000, 12, 31),
            ),
        ).forEach { case ->
            it(case.description) {
                // Arrange
                val document = document().copy(
                    fullName = case.fullName,
                    fnr = case.fnr,
                    birthDate = case.birthDate,
                )
                // Act
                val dialog = document.toDialogEntity()
                // Assert
                assertSoftly(dialog) {
                    title shouldBe case.expectedTitle
                    summary shouldBe """
                    Her finner du alle dialogmøtebrev fra Nav og oppfølgingsplaner utarbeidet av nærmeste leder for ${case.expectedSummaryName}.
                    Innholdet er tilgjengelig i 4 måneder fra delingsdatoen. 
                    """.trimIndent()
                    birthDate shouldBe case.expectedBirthDate
                    fnr shouldBe document.fnr
                    orgNumber shouldBe document.orgNumber
                }
            }
        }
    })

private data class DialogCase(
    val description: String,
    val fullName: String?,
    val fnr: String,
    val birthDate: LocalDate?,
    val expectedTitle: String,
    val expectedSummaryName: String,
    val expectedBirthDate: LocalDate?,
)
