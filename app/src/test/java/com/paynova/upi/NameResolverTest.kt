package com.paynova.upi

import com.paynova.upi.payment.NameResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NameResolverTest {
    @Test fun qrNameWins() = assertEquals("Ram Store", NameResolver.resolve("Ram Store", "x@ybl").name)
    @Test fun genericFallsBackToBrand() =
        assertEquals("BharatPe Merchant", NameResolver.resolve("Verified Merchant", "BHARATPE.9J0T0D1D3T821738@unitype").name)
    @Test fun personVpa() = assertEquals("Rahul Sharma", NameResolver.fromVpa("rahul.sharma123@okaxis"))
    @Test fun phoneVpaHasNoName() = assertNull(NameResolver.fromVpa("9876543210@ybl"))
}
