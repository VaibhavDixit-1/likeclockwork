package com.likeclockwork.app.ui.symbol

import com.likeclockwork.app.ui.icons.AppIconRef
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.shared.Symbol

fun Symbol.Icon.appIconRef(): AppIconRef = when (iconEnum) {
    Symbol.Icon.IconEnum.book -> AppIcons.book
    Symbol.Icon.IconEnum.case -> AppIcons.case
    Symbol.Icon.IconEnum.timer -> AppIcons.timer
    Symbol.Icon.IconEnum.exercise -> AppIcons.exercise
    Symbol.Icon.IconEnum.piano -> AppIcons.piano
    Symbol.Icon.IconEnum.music_note -> AppIcons.musicNote
    Symbol.Icon.IconEnum.option -> AppIcons.option
    Symbol.Icon.IconEnum.graduationcap -> AppIcons.graduationCap
    Symbol.Icon.IconEnum.megaphone -> AppIcons.megaphone
    Symbol.Icon.IconEnum.instruments -> AppIcons.instruments
    Symbol.Icon.IconEnum.meditation -> AppIcons.meditation
    Symbol.Icon.IconEnum.rocket -> AppIcons.rocket
    Symbol.Icon.IconEnum.flask -> AppIcons.flask
    Symbol.Icon.IconEnum.compass -> AppIcons.compass
    Symbol.Icon.IconEnum.gamecontroller -> AppIcons.gameController
    Symbol.Icon.IconEnum.soccerball -> AppIcons.soccerBall
    Symbol.Icon.IconEnum.hiking -> AppIcons.hiking
    Symbol.Icon.IconEnum.bus -> AppIcons.bus
    Symbol.Icon.IconEnum.bulb -> AppIcons.bulb
    Symbol.Icon.IconEnum.bolt -> AppIcons.bolt
    Symbol.Icon.IconEnum.inbox -> AppIcons.inbox
    Symbol.Icon.IconEnum.sun -> AppIcons.sun
    Symbol.Icon.IconEnum.moon -> AppIcons.moon
    Symbol.Icon.IconEnum.moon_stars -> AppIcons.moonStars
    Symbol.Icon.IconEnum.film -> AppIcons.film
    Symbol.Icon.IconEnum.coffee -> AppIcons.coffee
    Symbol.Icon.IconEnum.tennis -> AppIcons.tennis
    Symbol.Icon.IconEnum.surfing -> AppIcons.surfing
    Symbol.Icon.IconEnum.skiing -> AppIcons.skiing
    Symbol.Icon.IconEnum.fork_knife -> AppIcons.forkKnife
    Symbol.Icon.IconEnum.hockey -> AppIcons.hockey
    Symbol.Icon.IconEnum.pencil_note -> AppIcons.pencilNote
    Symbol.Icon.IconEnum.flame -> AppIcons.flame
    Symbol.Icon.IconEnum.shower -> AppIcons.shower
    Symbol.Icon.IconEnum.tv -> AppIcons.tv
    Symbol.Icon.IconEnum.number -> AppIcons.number
    Symbol.Icon.IconEnum.pin -> AppIcons.pin
    Symbol.Icon.IconEnum.magnifyingglass -> AppIcons.search
    Symbol.Icon.IconEnum.gear -> AppIcons.gear
    Symbol.Icon.IconEnum.question -> AppIcons.question
}
