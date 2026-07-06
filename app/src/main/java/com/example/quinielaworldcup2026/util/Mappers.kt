package com.example.quinielaworldcup2026.util

import com.example.quinielaworldcup2026.data.local.entity.GroupEntity
import com.example.quinielaworldcup2026.data.local.entity.MatchEntity
import com.example.quinielaworldcup2026.data.local.entity.PredictionEntity
import com.example.quinielaworldcup2026.data.local.entity.StadiumEntity
import com.example.quinielaworldcup2026.data.local.entity.UserEntity
import com.example.quinielaworldcup2026.data.remote.dto.GroupDto
import com.example.quinielaworldcup2026.data.remote.dto.MatchDto
import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.data.remote.dto.StadiumDto
import com.example.quinielaworldcup2026.data.remote.dto.UserDto
import com.example.quinielaworldcup2026.domain.model.Group
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.domain.model.Prediction
import com.example.quinielaworldcup2026.domain.model.Stadium
import com.example.quinielaworldcup2026.domain.model.User

// DTO → Entity
fun UserDto.toEntity() = UserEntity(
    id               = 1,
    name             = name,
    email            = email,
    points           = totalScore,
    groupsCount      = groupsCount,
    predictionsCount = predictionsCount
)

fun GroupDto.toEntity() = GroupEntity(
    id           = id,
    name         = name.orEmpty(),
    code         = inviteCode.orEmpty(),
    membersCount = participantsCount ?: 0,
    createdAt    = createdAt.orEmpty(),
    userScore    = userScore ?: 0
)

fun MatchDto.toEntity() = MatchEntity(
    id          = id,
    homeTeam    = homeTeam.orEmpty(),
    awayTeam    = awayTeam.orEmpty(),
    homeScore   = homeScore,
    awayScore   = awayScore,
    date        = matchDate.orEmpty(),
    stadiumId   = stadium?.id,
    stadiumName = stadium?.name.orEmpty(),
    stadiumCity = stadium?.city.orEmpty(),
    stage       = listOfNotNull(phase, groupName?.let { "Grupo $it" }).joinToString(" · ").ifEmpty { "Por definir" },
    status      = status.orEmpty()
)

fun PredictionDto.toEntity() = PredictionEntity(
    id           = id,
    matchId      = matchId,
    homeScore    = homeScore,
    awayScore    = awayScore,
    pointsEarned = pointsEarned,
    status       = status
)

// DTO → Domain (directo, preserva campos que no están en Room)
fun UserDto.toDomain() = User(
    id               = 1,
    name             = name,
    email            = email,
    points           = totalScore,
    groupsCount      = groupsCount,
    predictionsCount = predictionsCount
)

// Entity → Domain
fun UserEntity.toDomain() = User(
    id               = id,
    name             = name,
    email            = email,
    points           = points,
    groupsCount      = groupsCount,
    predictionsCount = predictionsCount
)

fun GroupEntity.toDomain() = Group(
    id           = id,
    name         = name,
    code         = code,
    membersCount = membersCount,
    createdAt    = createdAt,
    userScore    = userScore
)

fun MatchEntity.toDomain() = Match(
    id          = id,
    homeTeam    = homeTeam,
    awayTeam    = awayTeam,
    homeScore   = homeScore,
    awayScore   = awayScore,
    date        = date,
    stadiumId   = stadiumId,
    stadiumName = stadiumName,
    stadiumCity = stadiumCity,
    stage       = stage,
    status      = status
)

fun PredictionEntity.toDomain() = Prediction(
    id           = id,
    matchId      = matchId,
    homeScore    = homeScore,
    awayScore    = awayScore,
    pointsEarned = pointsEarned,
    status       = status
)

// Entity → DTO (para fallback offline, las pantallas aún usan PredictionDto)
fun PredictionEntity.toDto() = PredictionDto(
    id           = id,
    matchId      = matchId,
    homeScore    = homeScore,
    awayScore    = awayScore,
    pointsEarned = pointsEarned,
    status       = status,
    match        = null
)

// Stadium mappers
fun StadiumDto.toEntity() = StadiumEntity(id, name, city, country, latitude, longitude, capacity)
fun StadiumDto.toDomain() = Stadium(id, name, city, country, latitude, longitude, capacity)
fun StadiumEntity.toDomain() = Stadium(id, name, city, country, latitude, longitude, capacity)