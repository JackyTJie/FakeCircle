package io.github.fakecircle

import org.junit.Assert.*
import org.junit.Test

class NicknamesTest {
    private val previous=listOf("旧默认甲","旧默认乙","旧默认丙")
    private val current=listOf("Lumière","胡小可","Cris7")
    @Test fun upgradesDefaultsWhilePreservingEditedNamesAndAllRelationships() {
        val people=listOf(Person("friend_0","旧默认甲","custom-avatar",signature="签名"),
            Person("friend_1","我改过的名字","avatar2"),Person("friend_2","旧默认丙","avatar3",nameEdited=true))
        val post=Post(author="friend_0",likes=listOf("friend_1"),comments=listOf(Comment(author="friend_2",text="hi",replyTo="friend_0")))
        val data=AppData(people=people,posts=listOf(post),nicknamePresetVersion=1)
        val migrated=Nicknames.upgrade(data,previous,current)
        assertEquals(listOf("Lumière","我改过的名字","旧默认丙"),migrated.people.map{it.name})
        assertEquals("custom-avatar",migrated.people[0].avatar)
        assertEquals("签名",migrated.people[0].signature)
        assertEquals(data.me,migrated.me);assertEquals(data.posts,migrated.posts)
        assertEquals(2,migrated.nicknamePresetVersion)
        assertSame(migrated,Nicknames.upgrade(migrated,previous,current))
    }
    @Test fun legacyJsonGetsVersionOneAndCanBeMigrated() {
        val encoded=DataCodec.encode(AppData(people=listOf(Person("friend_0","旧默认甲","a")),posts=emptyList()))
        val legacy=org.json.JSONObject(encoded).apply {remove("nicknamePresetVersion");getJSONArray("people").getJSONObject(0).remove("nameEdited")}
        val decoded=DataCodec.decode(legacy.toString())
        assertEquals(1,decoded.nicknamePresetVersion)
        assertFalse(decoded.people[0].nameEdited)
        assertEquals("Lumière",Nicknames.upgrade(decoded,previous,current).people[0].name)
    }
    @Test fun batchRenameKeepsIdsAvatarsAndCustomNamesAcrossNextUpgrade() {
        val people=listOf(Person("friend_0","旧默认甲","a"),Person("friend_1","旧默认乙","b"))
        val renamed=Nicknames.rename(people,listOf("Lin","咕噜 😴"))
        assertEquals(people.map{it.id},renamed.map{it.id});assertEquals(people.map{it.avatar},renamed.map{it.avatar})
        assertTrue(renamed.all{it.nameEdited})
        val data=AppData(people=renamed,posts=emptyList(),nicknamePresetVersion=1)
        assertEquals(renamed,Nicknames.upgrade(data,previous,current).people)
    }
    @Test fun batchValidationRejectsCountDuplicatesAndLongNames() {
        assertNotNull(Nicknames.validate("Lin\nLin",2))
        assertNotNull(Nicknames.validate("Lin",2))
        assertNotNull(Nicknames.validate("a".repeat(31),1))
        assertNull(Nicknames.validate("Lumière\n厘米z\n咕噜 😴",3))
    }
    @Test fun countsEmojiAsCodePointsRatherThanUtf16Surrogates() {
        assertNull(Nicknames.validate("😴".repeat(30),1))
        assertNotNull(Nicknames.validate("😴".repeat(31),1))
    }
}
