package com.edinson.pelispedialatino

import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class PelispediaLatinoPlugin : BasePlugin() {
    override fun load() { registerMainAPI(PelispediaLatinoProvider()) }
}
