package de.passtinsportal.app

import de.passtinsportal.app.data.ImportProblem
import de.passtinsportal.app.data.undecodableReason
import de.passtinsportal.core.ImageFormat
import org.junit.Assert.assertEquals
import org.junit.Test

/** Which message a photo gets when its structure is fine but Android cannot decode it. */
class ImportGruendeTest {
    @Test
    fun `HEIC unter Android 9 bekommt den Versionshinweis, danach nicht beschaedigt`() {
        assertEquals(ImportProblem.Reason.UNSUPPORTED, undecodableReason(ImageFormat.HEIF, 26))
        assertEquals(ImportProblem.Reason.UNSUPPORTED, undecodableReason(ImageFormat.HEIF, 27))
        assertEquals(ImportProblem.Reason.UNREADABLE, undecodableReason(ImageFormat.HEIF, 28))
        assertEquals(ImportProblem.Reason.UNREADABLE, undecodableReason(ImageFormat.HEIF, 36))
        assertEquals(ImportProblem.Reason.DAMAGED, undecodableReason(ImageFormat.JPEG, 26))
        assertEquals(ImportProblem.Reason.DAMAGED, undecodableReason(ImageFormat.WEBP, 36))
        assertEquals(ImportProblem.Reason.UNREADABLE, undecodableReason(ImageFormat.UNKNOWN, 36))
    }
}
