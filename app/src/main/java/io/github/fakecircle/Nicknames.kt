package io.github.fakecircle

/** Stable contact IDs keep existing posts, likes, replies and avatars connected after renaming. */
object Nicknames {
    const val PRESET_VERSION = 2

    fun upgrade(data: AppData, previous: List<String>, current: List<String>): AppData {
        if (data.nicknamePresetVersion >= PRESET_VERSION) return data
        val upgraded = data.people.map { person ->
            val index = person.id.removePrefix("friend_").toIntOrNull()
            if (index != null && person.id == "friend_$index" && !person.nameEdited &&
                previous.getOrNull(index) == person.name && current.getOrNull(index) != null) {
                person.copy(name = current[index])
            } else person
        }
        return data.copy(people = upgraded, nicknamePresetVersion = PRESET_VERSION)
    }

    fun validate(lines: String, expectedCount: Int): String? {
        val names = parse(lines)
        return when {
            names.size != expectedCount -> "需要 $expectedCount 个昵称，当前 ${names.size} 个；一行一个，不增删联系人。"
            names.any { it.codePointCount(0, it.length) > 30 } -> "昵称最多 30 个字符。"
            names.distinct().size != names.size -> "有重复昵称，请修改后再保存。"
            else -> null
        }
    }

    fun parse(lines: String): List<String> = lines.lineSequence().map(String::trim).filter(String::isNotBlank).toList()

    fun rename(people: List<Person>, names: List<String>): List<Person> {
        require(names.size == people.size) { "昵称数量与联系人数量不一致" }
        return people.zip(names).map { (person, name) ->
            person.copy(name = name, nameEdited = person.nameEdited || name != person.name)
        }
    }
}
