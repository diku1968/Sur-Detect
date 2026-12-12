package com.example.audio.alignment

import com.example.audio.pitch.PitchFrame
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.max

class DtwAligner(private val config: AlignmentConfig = AlignmentConfig()) {

    fun align(refFrames: List<PitchFrame>, usrFrames: List<PitchFrame>): AlignmentResult {
        // Downsample frames if excessively large to prevent OutOfMemoryError on long audio files
        val maxFrames = 1500
        val referenceFrames = if (refFrames.size > maxFrames) {
            val step = refFrames.size.toFloat() / maxFrames
            (0 until maxFrames).map { refFrames[(it * step).toInt().coerceAtMost(refFrames.size - 1)] }
        } else {
            refFrames
        }
        val userFrames = if (usrFrames.size > maxFrames) {
            val step = usrFrames.size.toFloat() / maxFrames
            (0 until maxFrames).map { usrFrames[(it * step).toInt().coerceAtMost(usrFrames.size - 1)] }
        } else {
            usrFrames
        }

        if (referenceFrames.isEmpty() || userFrames.isEmpty()) {
            val pairs = usrFrames.map { AlignedPair(null, it, 0f) }
            return AlignmentResult(pairs, 0f, 0f)
        }

        val n = referenceFrames.size
        val m = userFrames.size
        val dtw = Array(n + 1) { FloatArray(m + 1) { Float.MAX_VALUE } }
        dtw[0][0] = 0f

        val window = max(config.sakoeChibaWindow, abs(n - m))

        for (i in 1..n) {
            val jStart = max(1, i - window)
            val jEnd = min(m, i + window)
            for (j in jStart..jEnd) {
                val cost = pitchDistance(referenceFrames[i - 1], userFrames[j - 1])
                dtw[i][j] = cost + min(
                    dtw[i - 1][j],     // insertion
                    min(dtw[i][j - 1], // deletion
                        dtw[i - 1][j - 1]) // match
                )
            }
        }

        // Backtrack
        var i = n
        var j = m
        val path = mutableListOf<Pair<Int, Int>>()
        path.add(Pair(i, j))

        while (i > 1 || j > 1) {
            if (i == 1) {
                j--
            } else if (j == 1) {
                i--
            } else {
                val insertCost = dtw[i][j - 1]
                val deleteCost = dtw[i - 1][j]
                val matchCost = dtw[i - 1][j - 1]

                if (matchCost <= insertCost && matchCost <= deleteCost) {
                    i--
                    j--
                } else if (insertCost < deleteCost) {
                    j--
                } else {
                    i--
                }
            }
            path.add(Pair(i, j))
        }

        path.reverse()

        val alignedPairs = mutableListOf<AlignedPair>()
        var totalCost = 0f

        for (p in path) {
            val refIdx = p.first - 1
            val usrIdx = p.second - 1
            val refFrame = if (refIdx in referenceFrames.indices) referenceFrames[refIdx] else null
            val usrFrame = userFrames[usrIdx]
            val cost = if (refFrame != null) pitchDistance(refFrame, usrFrame) else 100f
            totalCost += cost
            alignedPairs.add(AlignedPair(refFrame, usrFrame, cost))
        }

        val avgCost = if (alignedPairs.isNotEmpty()) totalCost / alignedPairs.size else 0f
        val confidence = (1f - (avgCost / 500f)).coerceIn(0f, 1f)

        return AlignmentResult(
            alignedPairs = alignedPairs,
            totalCost = totalCost,
            alignmentConfidence = confidence
        )
    }

    private fun pitchDistance(ref: PitchFrame, usr: PitchFrame): Float {
        if (!ref.isVoiced || !usr.isVoiced) return 150f
        val diffSemitones = (usr.midiNote - ref.midiNote) * 100f + (usr.cents - ref.cents)
        return abs(diffSemitones)
    }
}
