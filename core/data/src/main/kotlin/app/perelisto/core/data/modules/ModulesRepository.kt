package app.perelisto.core.data.modules

/** The repository Perelisto's installable modules live in: github.com/qbitoks/perelisto-modules. */
object ModulesRepository {
    private const val RAW = "https://raw.githubusercontent.com/qbitoks/perelisto-modules/main/"
    const val MODULES_JSON = RAW + "modules.json"
    /** Perelisto's project page, linked from «О приложении». */
    const val APP_PAGE = "https://github.com/qbitoks/perelisto"
    /** Perelisto's own releases: `release-metadata.json` of the latest one tells about an update. */
    const val APP_METADATA = "https://github.com/qbitoks/perelisto/releases/latest/download/release-metadata.json"
    const val APP_RELEASES = "https://github.com/qbitoks/perelisto/releases/latest/download/"
}
