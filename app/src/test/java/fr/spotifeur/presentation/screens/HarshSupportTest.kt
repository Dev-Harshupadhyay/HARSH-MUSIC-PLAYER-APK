package fr.spotifeur.presentation.screens

import org.junit.Assert.*
import org.junit.Test
import java.net.URI
import java.net.URLDecoder

class HarshSupportTest {
    @Test fun deepLinkTargetsTheRequestedIdWithoutPreselectingAnAmount() {
        val uri = URI(HarshSupport.UPI_URI)
        assertEquals("upi", uri.scheme)
        assertEquals("pay", uri.host)
        val query = uri.rawQuery.split('&').associate { it.substringBefore('=') to URLDecoder.decode(it.substringAfter('='), "UTF-8") }
        assertEquals("pmharsh@fam", query["pa"])
        assertEquals(HarshSupport.UPI_ID, query["pa"])
        assertEquals("INR", query["cu"])
        assertFalse(query.containsKey("am"))
    }
    @Test fun websiteIsTheUsersExactHttpsAddress() {
        assertEquals("https://new-profotilo-flame.vercel.app/", HarshSupport.WEBSITE)
    }
}
