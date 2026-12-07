package com.example.data.routing

import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.FacilityEntity
import java.util.PriorityQueue
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class RoutePreference(val label: String) {
    QUICKEST("Quickest"),
    SHADED("Shaded Walk"),
    ACCESSIBLE("Accessible / Flat")
}

enum class TurnDirection {
    START,
    STRAIGHT,
    LEFT,
    RIGHT,
    ARRIVE
}

data class RouteStep(
    val instruction: String,
    val roadName: String,
    val distanceMeters: Int,
    val direction: TurnDirection
)

data class ComputedCampusRoute(
    val origin: FacilityEntity,
    val destination: FacilityEntity,
    val preference: RoutePreference,
    val totalDistanceMeters: Int,
    val estimatedMinutes: Int,
    val pathPoints: List<Pair<Float, Float>>,
    val steps: List<RouteStep>,
    val bypassedConstructionCount: Int = 0
)

private data class RoadNode(
    val id: String,
    val name: String,
    val x: Float,
    val y: Float
)

private data class RoadEdge(
    val to: String,
    val roadName: String,
    val shadedFactor: Float = 1.0f,
    val accessibleFactor: Float = 1.0f
)

object CampusRouteEngine {
    // Calibrated to the updated 1199x1312 REVA Campus Blueprint scale bar (0 - 50 - 100 - 200 m)
    private const val BLUEPRINT_WIDTH_METERS = 740f
    private const val BLUEPRINT_HEIGHT_METERS = 810f

    private val nodes: Map<String, RoadNode> = listOf(
        RoadNode("n_gate", "Main Gate Roundabout", 0.115f, 0.160f),
        RoadNode("n_nw", "North-West Avenue Junction", 0.262f, 0.160f),
        RoadNode("n_roundabout", "North Campus Roundabout", 0.450f, 0.160f),
        RoadNode("n_bus", "Campus Bus Stop Bay", 0.450f, 0.088f),
        RoadNode("n_west_eng", "Engineering Block Walkway", 0.262f, 0.275f),
        RoadNode("n_west_mid", "Visvesvaraya & Central Park Junction", 0.262f, 0.415f),
        RoadNode("n_west_mgmt", "REVA Library & Courtyard Path", 0.262f, 0.530f),
        RoadNode("n_sw_cross", "South Knowledge Boulevard West", 0.262f, 0.700f),
        RoadNode("n_sw_acad", "REVA Tanaga Boulevard", 0.285f, 0.895f),
        RoadNode("n_center_north", "Sports Oval West Gate", 0.450f, 0.260f),
        RoadNode("n_center_mid", "Central Park & Hostel Junction", 0.450f, 0.415f),
        RoadNode("n_park_path", "Central Green Park Shaded Walkway", 0.362f, 0.475f),
        RoadNode("n_center_h2", "Boys Hostel 2 Promenade", 0.450f, 0.558f),
        RoadNode("n_sc_cross", "Library & Girls Hostel Crossroad", 0.450f, 0.700f),
        RoadNode("n_lib_nest", "Central Library & REVA NEST Lane", 0.468f, 0.840f),
        RoadNode("n_east_north", "Hostel & Faculty North Junction", 0.642f, 0.415f),
        RoadNode("n_east_mid", "Faculty Quarters Avenue", 0.642f, 0.558f),
        RoadNode("n_east_south", "Girls Hostel & South-East Junction", 0.642f, 0.700f),
        RoadNode("n_zagreb", "Zagreb House Garden Trail", 0.615f, 0.785f),
        RoadNode("n_sports_east", "East Sports Perimeter Junction", 0.770f, 0.415f),
        RoadNode("n_playground", "REVA Play Ground Entry", 0.770f, 0.368f),
        RoadNode("n_basketball", "Basketball Court Walkway", 0.770f, 0.292f),
        RoadNode("n_volleyball", "Volleyball Court Walkway", 0.770f, 0.205f)
    ).associateBy { it.id }

    private val adjacency: Map<String, List<RoadEdge>> = buildMap {
        fun link(
            a: String,
            b: String,
            roadName: String,
            shadedFactor: Float = 1.0f,
            accessibleFactor: Float = 1.0f
        ) {
            getOrPut(a) { mutableListOf() }.let { (it as MutableList).add(RoadEdge(b, roadName, shadedFactor, accessibleFactor)) }
            getOrPut(b) { mutableListOf() }.let { (it as MutableList).add(RoadEdge(a, roadName, shadedFactor, accessibleFactor)) }
        }

        // Northern Avenue
        link("n_gate", "n_nw", "North Entrance Avenue", shadedFactor = 0.95f, accessibleFactor = 0.9f)
        link("n_nw", "n_roundabout", "North Campus Road", shadedFactor = 0.9f, accessibleFactor = 0.9f)
        link("n_roundabout", "n_bus", "Bus Stop Connector", shadedFactor = 1.0f, accessibleFactor = 0.95f)

        // West Academic Boulevard
        link("n_nw", "n_west_eng", "West Academic Boulevard", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_west_eng", "n_west_mid", "West Academic Boulevard", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_west_mid", "n_west_mgmt", "West Academic Boulevard", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_west_mgmt", "n_sw_cross", "West Academic Boulevard", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_sw_cross", "n_sw_acad", "REVA Tanaga Avenue", shadedFactor = 0.9f, accessibleFactor = 0.95f)

        // Central Park Shaded Walkways & East-West Mid Crossroad
        link("n_west_mid", "n_center_mid", "Central Park South Avenue", shadedFactor = 0.80f, accessibleFactor = 0.9f)
        link("n_west_mgmt", "n_park_path", "Central Courtyard Walk", shadedFactor = 0.65f, accessibleFactor = 1.10f)
        link("n_park_path", "n_center_h2", "Amphitheatre Garden Path", shadedFactor = 0.65f, accessibleFactor = 1.10f)
        link("n_center_mid", "n_park_path", "Central Green Park Trail", shadedFactor = 0.65f, accessibleFactor = 1.10f)

        // Central Avenue (North Roundabout -> Library & REVA NEST)
        link("n_roundabout", "n_center_north", "Sports Oval West Road", shadedFactor = 0.95f, accessibleFactor = 0.9f)
        link("n_center_north", "n_center_mid", "Sports Oval West Road", shadedFactor = 0.95f, accessibleFactor = 0.9f)
        link("n_center_mid", "n_center_h2", "Hostel Central Promenade", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_center_h2", "n_sc_cross", "Hostel Central Promenade", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_sc_cross", "n_lib_nest", "Library & REVA NEST Lane", shadedFactor = 0.80f, accessibleFactor = 0.95f)
        link("n_sw_acad", "n_lib_nest", "South Campus Perimeter Drive", shadedFactor = 0.85f, accessibleFactor = 0.95f)

        // South Knowledge Boulevard
        link("n_sw_cross", "n_sc_cross", "South Knowledge Boulevard", shadedFactor = 0.85f, accessibleFactor = 0.9f)
        link("n_sc_cross", "n_east_south", "South Residential Boulevard", shadedFactor = 0.85f, accessibleFactor = 0.9f)

        // East Residential & Sports Courts Corridor
        link("n_center_mid", "n_east_north", "Hostel North Crossway", shadedFactor = 0.9f, accessibleFactor = 0.9f)
        link("n_east_north", "n_east_mid", "Faculty Quarters Avenue", shadedFactor = 0.80f, accessibleFactor = 0.9f)
        link("n_east_mid", "n_east_south", "Faculty Quarters Avenue", shadedFactor = 0.80f, accessibleFactor = 0.9f)
        link("n_east_south", "n_zagreb", "Zagreb House Green Path", shadedFactor = 0.75f, accessibleFactor = 1.0f)
        link("n_east_north", "n_sports_east", "East Sports Perimeter Road", shadedFactor = 0.90f, accessibleFactor = 0.95f)
        link("n_sports_east", "n_playground", "East Sports Courts Path", shadedFactor = 0.88f, accessibleFactor = 0.95f)
        link("n_playground", "n_basketball", "East Sports Courts Path", shadedFactor = 0.88f, accessibleFactor = 0.95f)
        link("n_basketball", "n_volleyball", "East Sports Courts Path", shadedFactor = 0.88f, accessibleFactor = 0.95f)
    }

    private fun metersBetween(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = (x2 - x1) * BLUEPRINT_WIDTH_METERS
        val dy = (y2 - y1) * BLUEPRINT_HEIGHT_METERS
        return hypot(dx, dy)
    }

    private fun nearestNodeId(x: Float, y: Float): String {
        return nodes.values.minBy { metersBetween(x, y, it.x, it.y) }.id
    }

    fun computeRoute(
        origin: FacilityEntity,
        destination: FacilityEntity,
        preference: RoutePreference = RoutePreference.QUICKEST,
        activeConstructions: List<ConstructionZoneEntity> = emptyList()
    ): ComputedCampusRoute {
        if (origin.id == destination.id) {
            return ComputedCampusRoute(
                origin = origin,
                destination = destination,
                preference = preference,
                totalDistanceMeters = 0,
                estimatedMinutes = 1,
                pathPoints = listOf(origin.mapX to origin.mapY),
                steps = listOf(
                    RouteStep(
                        instruction = "You are already at ${destination.name}",
                        roadName = destination.locationLabel,
                        distanceMeters = 0,
                        direction = TurnDirection.ARRIVE
                    )
                )
            )
        }

        val startNodeId = nearestNodeId(origin.mapX, origin.mapY)
        val endNodeId = nearestNodeId(destination.mapX, destination.mapY)
        val blockedZones = activeConstructions.filter { it.isActive && it.severity.equals("BLOCKED", ignoreCase = true) }

        // Dijkstra shortest path on campus road graph (avoiding active BLOCKED construction zones)
        val dist = mutableMapOf<String, Float>().withDefault { Float.POSITIVE_INFINITY }
        val prevNode = mutableMapOf<String, String>()
        val prevRoad = mutableMapOf<String, String>()
        val pq = PriorityQueue<Pair<String, Float>>(compareBy { it.second })

        dist[startNodeId] = 0f
        pq.add(startNodeId to 0f)

        var bypassedCount = 0

        while (pq.isNotEmpty()) {
            val (u, d) = pq.poll() ?: break
            if (d > dist.getValue(u)) continue
            if (u == endNodeId) break

            val uNode = nodes[u] ?: continue
            for (edge in adjacency[u].orEmpty()) {
                val vNode = nodes[edge.to] ?: continue
                val baseMeters = metersBetween(uNode.x, uNode.y, vNode.x, vNode.y)
                val weightFactor = when (preference) {
                    RoutePreference.QUICKEST -> 1.0f
                    RoutePreference.SHADED -> edge.shadedFactor
                    RoutePreference.ACCESSIBLE -> edge.accessibleFactor
                }
                val midX = (uNode.x + vNode.x) / 2f
                val midY = (uNode.y + vNode.y) / 2f
                val hitsBlocked = blockedZones.any { zone ->
                    hypot(zone.mapX - midX, zone.mapY - midY) < 0.055f ||
                        hypot(zone.mapX - vNode.x, zone.mapY - vNode.y) < 0.045f
                }
                val constructionPenalty = if (hitsBlocked) {
                    bypassedCount++
                    4.5f
                } else {
                    1.0f
                }
                val cand = d + baseMeters * weightFactor * constructionPenalty
                if (cand < dist.getValue(edge.to)) {
                    dist[edge.to] = cand
                    prevNode[edge.to] = u
                    prevRoad[edge.to] = edge.roadName
                    pq.add(edge.to to cand)
                }
            }
        }

        val nodeSequence = mutableListOf<String>()
        var curr: String? = endNodeId
        while (curr != null) {
            nodeSequence.add(curr)
            curr = prevNode[curr]
        }
        nodeSequence.reverse()

        val points = mutableListOf<Pair<Float, Float>>()
        points.add(origin.mapX to origin.mapY)
        nodeSequence.mapNotNull { nodes[it] }.forEach { points.add(it.x to it.y) }
        points.add(destination.mapX to destination.mapY)

        // Build clean step-by-step directions
        val steps = mutableListOf<RouteStep>()
        var totalMeters = 0f

        val firstNode = nodes[nodeSequence.firstOrNull()]
        if (firstNode != null) {
            val entryMeters = metersBetween(origin.mapX, origin.mapY, firstNode.x, firstNode.y)
            totalMeters += entryMeters
            steps.add(
                RouteStep(
                    instruction = "Start from ${origin.name} toward ${firstNode.name}",
                    roadName = origin.locationLabel,
                    distanceMeters = entryMeters.roundToInt().coerceAtLeast(15),
                    direction = TurnDirection.START
                )
            )
        }

        for (i in 0 until nodeSequence.size - 1) {
            val a = nodes[nodeSequence[i]] ?: continue
            val b = nodes[nodeSequence[i + 1]] ?: continue
            val segMeters = metersBetween(a.x, a.y, b.x, b.y)
            totalMeters += segMeters
            val road = prevRoad[b.id] ?: "Campus Walkway"

            val turn = if (i == 0) {
                TurnDirection.STRAIGHT
            } else {
                val p = nodes[nodeSequence[i - 1]]
                if (p != null) computeTurn(p, a, b) else TurnDirection.STRAIGHT
            }

            val verb = when (turn) {
                TurnDirection.LEFT -> "Turn left onto"
                TurnDirection.RIGHT -> "Turn right onto"
                else -> "Continue along"
            }

            // Merge consecutive segments on the same road if straight
            val lastStep = steps.lastOrNull()
            if (lastStep != null && lastStep.roadName == road && turn == TurnDirection.STRAIGHT && lastStep.direction != TurnDirection.START) {
                steps[steps.lastIndex] = lastStep.copy(
                    distanceMeters = lastStep.distanceMeters + segMeters.roundToInt()
                )
            } else {
                steps.add(
                    RouteStep(
                        instruction = "$verb $road toward ${b.name}",
                        roadName = road,
                        distanceMeters = segMeters.roundToInt().coerceAtLeast(20),
                        direction = turn
                    )
                )
            }
        }

        val lastNode = nodes[nodeSequence.lastOrNull()]
        if (lastNode != null) {
            val finalMeters = metersBetween(lastNode.x, lastNode.y, destination.mapX, destination.mapY)
            totalMeters += finalMeters
            steps.add(
                RouteStep(
                    instruction = "Arrive at ${destination.name}",
                    roadName = destination.building,
                    distanceMeters = finalMeters.roundToInt().coerceAtLeast(10),
                    direction = TurnDirection.ARRIVE
                )
            )
        }

        val finalDistance = totalMeters.roundToInt().coerceAtLeast(35)
        val paceMetersPerMin = if (preference == RoutePreference.ACCESSIBLE) 62f else 78f
        val minutes = (finalDistance / paceMetersPerMin).roundToInt().coerceAtLeast(1)

        return ComputedCampusRoute(
            origin = origin,
            destination = destination,
            preference = preference,
            totalDistanceMeters = finalDistance,
            estimatedMinutes = minutes,
            pathPoints = points,
            steps = steps,
            bypassedConstructionCount = bypassedCount.coerceAtMost(blockedZones.size)
        )
    }

    private fun computeTurn(prev: RoadNode, curr: RoadNode, next: RoadNode): TurnDirection {
        val v1x = curr.x - prev.x
        val v1y = curr.y - prev.y
        val v2x = next.x - curr.x
        val v2y = next.y - curr.y
        val cross = v1x * v2y - v1y * v2x
        return when {
            cross > 0.002f -> TurnDirection.RIGHT
            cross < -0.002f -> TurnDirection.LEFT
            else -> TurnDirection.STRAIGHT
        }
    }
}
