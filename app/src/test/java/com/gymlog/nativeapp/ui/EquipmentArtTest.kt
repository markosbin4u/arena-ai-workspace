package com.gymlog.nativeapp.ui

import com.gymlog.nativeapp.data.EquipmentCatalog
import com.gymlog.nativeapp.ui.components.EquipmentArt
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * حراسة تغطية صور الأجهزة.
 *
 * كل جهاز في [EquipmentCatalog] يجب أن يكون له صورة فوتوغرافية مُعلنة في
 * [EquipmentArt]. إن نُسي معرّف أو حُذف ملف من `res/drawable-nodpi` يفشل هذا
 * الاختبار مباشرة بدل أن يسقط الجهاز بصمت إلى الرسم المتجهي في الواجهة.
 */
class EquipmentArtTest {

    private val drawableDir: File? = listOf(
        File("src/main/res/drawable-nodpi"),
        File("app/src/main/res/drawable-nodpi"),
    ).firstOrNull { it.isDirectory }

    @Test
    fun everyEquipmentHasPhoto() {
        val missing = EquipmentCatalog.all.map { it.id }.filterNot { EquipmentArt.hasPhoto(it) }
        assertEquals("أجهزة بلا صورة: $missing", 0, missing.size)
    }

    @Test
    fun eachPhotoFileExistsOnDisk() {
        val dir = drawableDir
        if (dir == null) return
        val missing = EquipmentCatalog.all
            .map { it.id }
            .filter { EquipmentArt.hasPhoto(it) }
            .filterNot { File(dir, "eq_$it.jpg").exists() }

        assertEquals("ملفات صور مفقودة: $missing", 0, missing.size)
    }

    @Test
    fun photoIdsAreUnique() {
        val ids = EquipmentCatalog.all.map { it.id }
        assertEquals("معرّفات مكررة", ids.size, ids.toSet().size)
    }

    @Test
    fun reportsFullCoverage() {
        assertEquals(EquipmentCatalog.all.size, EquipmentArt.photoCount)
    }
}
