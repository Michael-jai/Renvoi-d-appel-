package com.michael.renvoiappel.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MmiCodeBuilderTest {

    @Test fun unconditional() =
        assertEquals("**21*+33612345678#", MmiCodeBuilder.activate(ForwardingType.UNCONDITIONAL, "+33 6 12 34 56 78"))

    @Test fun busy() =
        assertEquals("**67*0612345678#", MmiCodeBuilder.activate(ForwardingType.BUSY, "06.12.34.56.78"))

    @Test fun noReplyWithDelay() =
        assertEquals("**61*0612345678**15#", MmiCodeBuilder.activate(ForwardingType.NO_REPLY, "0612345678", 15))

    @Test(expected = IllegalArgumentException::class)
    fun noReplyRejectsBadDelay() {
        MmiCodeBuilder.activate(ForwardingType.NO_REPLY, "0612345678", 12)
    }

    @Test fun notReachable() =
        assertEquals("**62*0612345678#", MmiCodeBuilder.activate(ForwardingType.NOT_REACHABLE, "06-12-34-56-78"))

    @Test fun deactivateAndQuery() {
        assertEquals("##21#", MmiCodeBuilder.deactivate(ForwardingType.UNCONDITIONAL))
        assertEquals("*#62#", MmiCodeBuilder.query(ForwardingType.NOT_REACHABLE))
        assertEquals("##002#", MmiCodeBuilder.deactivateAll())
        assertEquals("**004*0612345678#", MmiCodeBuilder.activateAllConditional("0612345678"))
    }

    @Test fun normalize() {
        assertEquals("+33612345678", MmiCodeBuilder.normalizeNumber("0033 6 12 34 56 78"))
        assertNull(MmiCodeBuilder.normalizeNumber("abc"))
        assertNull(MmiCodeBuilder.normalizeNumber("12"))
        assertNull(MmiCodeBuilder.normalizeNumber("06*12#"))
    }
}
