package com.sahl.bookmarks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class StringsParityTest {

    @Test
    fun englishAndArabicStringsHaveExactKeyParity() {
        val enFile = File("src/main/res/values/strings.xml")
        val arFile = File("src/main/res/values-ar/strings.xml")

        assertTrue("English strings.xml missing at ${enFile.absolutePath}", enFile.exists())
        assertTrue("Arabic strings.xml missing at ${arFile.absolutePath}", arFile.exists())

        val enKeys = extractKeys(enFile)
        val arKeys = extractKeys(arFile)

        assertEquals("Missing Arabic keys: ${enKeys - arKeys}", enKeys, arKeys)
    }

    private fun extractKeys(file: File): Set<String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val keys = linkedSetOf<String>()
        for (i in 0 until nodes.length) {
            val name = nodes.item(i).attributes?.getNamedItem("name")?.nodeValue
            if (!name.isNullOrBlank()) {
                keys.add(name)
            }
        }
        return keys
    }
}
