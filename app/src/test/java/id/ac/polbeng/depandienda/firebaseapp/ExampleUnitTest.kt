package id.ac.polbeng.depandienda.firebaseapp

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.valiktor.ConstraintViolationException
import org.valiktor.i18n.mapToMessage
import java.util.Locale

class ExampleUnitTest {
    @Test
    fun valiktorMessages_areInIndonesian() {
        try {
            EmployeeModel("1", "De", "de@a", 12, -9L)
            fail("Expected ConstraintViolationException")
        } catch (ex: ConstraintViolationException) {
            val localeId = Locale.forLanguageTag("id-ID")
            val message = ex.constraintViolations
                .mapToMessage(baseName = "messages", locale = localeId)
                .joinToString("\n") { "${it.property}: ${it.message}" }
            println("=== VALIKTOR OUTPUT ===\n$message")
            assertTrue(message.contains("Panjang karakter harus antara 3 sampai 30 karakter"))
            assertTrue(message.contains("Format alamat email tidak valid"))
            assertTrue(message.contains("Nilai harus di antara 17 sampai 55"))
            assertTrue(message.contains("Nilai harus lebih besar dari 0"))
            assertTrue(message.contains("Jumlah digit angka harus antara 6 sampai 10 digit"))
        }
    }
}
