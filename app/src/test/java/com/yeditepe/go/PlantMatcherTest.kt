package com.yeditepe.go

import com.yeditepe.go.data.PlantMatcher
import com.yeditepe.go.fake.FakeDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlantMatcherTest {
    @Test
    fun plantMatcher_TagText_PlantFound() {
        assertEquals(FakeDataSource.bayId, PlantMatcher.findInTagText(FakeDataSource.bayTagText)?.id)
    }

    @Test
    fun plantMatcher_TagTextWithWrongLetters_PlantFound() {
        assertEquals(FakeDataSource.bayId, PlantMatcher.findInTagText("DEFNE LAURUS NOBlLlS")?.id)
    }

    @Test
    fun plantMatcher_TurkishLetters_PlantFound() {
        assertEquals(FakeDataSource.hollyId, PlantMatcher.findInTagText("ÇOBAN PÜSKÜLÜ\nILEX AQUIFOLIUM")?.id)
    }

    @Test
    fun plantMatcher_RandomText_NoPlant() {
        assertNull(PlantMatcher.findInTagText("PLEASE KEEP OFF THE GRASS"))
    }

    @Test
    fun plantMatcher_ScientificNameWithAuthor_PlantFound() {
        assertEquals(FakeDataSource.bayId, PlantMatcher.findByScientificName("Laurus nobilis L.")?.id)
        assertNull(PlantMatcher.findByScientificName("Rosa canina L."))
    }
}
