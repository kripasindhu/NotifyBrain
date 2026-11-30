package com.kripasindhu.notifybrain
import org.junit.Test
import org.junit.Assert.*
class ClassifierTest {
 @Test fun priorities() { assertEquals("Urgent", Classifier.classify("Security alert")); assertEquals("Important", Classifier.classify("Interview tomorrow")); assertEquals("Promotions", Classifier.classify("Discount offer")); assertEquals("Other", Classifier.classify("Hello")) }
 @Test fun sensitive() { assertTrue(Classifier.sensitive("Your OTP is 123456")); assertFalse(Classifier.sensitive("Meeting tomorrow")) }
}