plugins {
    id("net.neoforged.moddev") version "2.0.149" apply false
}

stonecutter active "26.3"

stonecutter parameters {
    swaps["mod_version"] = "\"${properties["mod.version"]}\";"
    swaps["minecraft"] = "\"${current.version}\";"
}
