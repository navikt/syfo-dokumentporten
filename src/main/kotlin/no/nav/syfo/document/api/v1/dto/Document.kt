package no.nav.syfo.document.api.v1.dto

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue
import no.nav.syfo.document.api.v1.UNNAMED_EMPLOYEE
import no.nav.syfo.document.api.v1.birthDateFromIdent
import no.nav.syfo.document.api.v1.generateDialogTitle
import no.nav.syfo.document.db.DialogEntity
import no.nav.syfo.document.db.DocumentEntity
import no.nav.syfo.document.db.PersistedDialogEntity
import java.time.LocalDate
import java.util.UUID

data class Document(
    val documentId: UUID,
    val type: DocumentType,
    val content: ByteArray,
    val contentType: String,
    val fnr: String,
    val fullName: String?,
    val orgNumber: String,
    val title: String,
    val summary: String?,
    val birthDate: LocalDate?,
    val varselInstruks: VarselInstruks? = null,
) {
    fun toDocumentEntity(dialog: PersistedDialogEntity): DocumentEntity = DocumentEntity(
        documentId = documentId,
        type = type,
        contentType = contentType,
        title = title,
        summary = summary,
        linkId = UUID.randomUUID(),
        dialog = dialog,
    )

    // The birth date read from the ident is only shown in the title. birthDate stays null, so the birth date from
    // PDL replaces it when the dialog is fetched again.
    fun toDialogEntity(): DialogEntity = DialogEntity(
        title = generateDialogTitle(fullName, birthDate ?: birthDateFromIdent(fnr)),
        summary = """
            Her finner du alle dialogmøtebrev fra Nav og oppfølgingsplaner utarbeidet av nærmeste leder for ${fullName ?: UNNAMED_EMPLOYEE}.
            Innholdet er tilgjengelig i 4 måneder fra delingsdatoen. 
        """.trimIndent(),
        fnr = fnr,
        orgNumber = orgNumber,
        birthDate = birthDate,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Document

        if (documentId != other.documentId) return false
        if (type != other.type) return false
        if (!content.contentEquals(other.content)) return false
        if (contentType != other.contentType) return false
        if (fnr != other.fnr) return false
        if (fullName != other.fullName) return false
        if (orgNumber != other.orgNumber) return false
        if (title != other.title) return false
        if (summary != other.summary) return false
        if (birthDate != other.birthDate) return false
        if (varselInstruks != other.varselInstruks) return false

        return true
    }

    override fun hashCode(): Int {
        var result = documentId.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + content.contentHashCode()
        result = 31 * result + contentType.hashCode()
        result = 31 * result + fnr.hashCode()
        result = 31 * result + (fullName?.hashCode() ?: 0)
        result = 31 * result + orgNumber.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + (summary?.hashCode() ?: 0)
        result = 31 * result + (varselInstruks?.hashCode() ?: 0)
        return result
    }
}

enum class DocumentType(val displayName: String, val altinnResource: String? = null) {
    DIALOGMOTE("Dialogmøte", "nav_syfo_dialogmote"),
    OPPFOLGINGSPLAN("Oppfølgingsplan", "nav_syfo_oppfolgingsplan"),

    @JsonEnumDefaultValue
    UNDEFINED("Dokument");

    companion object {
        fun getAltinnResources() = entries.mapNotNull { it.altinnResource }
    }
}
