package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

object MinorArcanaCatalog {

    private data class SuitSpec(
        val suit: TarotSuit,
        val prefix: String,
        val element: String,
        val baseAstro: String,
        val domain: String,
        val cards: List<CardSeed>
    )

    private data class CardSeed(
        val rank: Int,
        val numeral: String,
        val title: String,
        val astro: String,
        val upKey: String,
        val revKey: String,
        val upMeaning: String,
        val revMeaning: String,
        val symbolism: String
    )

    private val suitSpecs: List<SuitSpec> = listOf(
        SuitSpec(
            TarotSuit.WANDS, "wands", "Fire", "Fire Signs", "Passion & Action",
            listOf(
                CardSeed(1, "I", "Ace of Wands", "Root of Fire", "Spark, creative birth, bold start", "Delayed ignition, low drive, scattered spark",
                    "A radiant creative spark breaks into view. Capture this surge of motivation and turn inspiration into a concrete first step.",
                    "Wait for genuine enthusiasm rather than forcing an empty start. Rest replenishes the ember.", "A luminous hand offering a sprouting wooden staff."),
                CardSeed(2, "II", "Two of Wands", "Mars in Aries", "Planning, horizon vision, expansion", "Playing small, hesitation, narrow view",
                    "Stand tall over what you have built and map the wider horizon ahead. Thoughtful planning multiplies your next bold move.",
                    "Comfort zones may feel safer than they truly are. Re-examine what quiet adventure keeps calling you.", "A visionary holding a miniature globe between battlements."),
                CardSeed(3, "III", "Three of Wands", "Sun in Aries", "Progress, anticipation, wider reach", "Delayed returns, shifting itinerary, impatience",
                    "Early efforts are sailing outward toward promise. Stay open to collaborations and unexpected horizons unfolding.",
                    "Timelines may stretch slightly before paying off. Refine your logistics while ships gather on the horizon.", "A figure gazing out at distant ships crossing bright waters."),
                CardSeed(4, "IV", "Four of Wands", "Venus in Aries", "Celebration, homecoming, milestone harmony", "Unsettled transition, private joy, tension",
                    "Pause to celebrate a meaningful threshold reached. Warmth, fellowship, and grounded harmony surround your efforts.",
                    "Wait for dust to settle before hosting the grand toast. Tend stability inside your immediate circle.", "Four garlanded staves framing a joyful courtyard gate."),
                CardSeed(5, "V", "Five of Wands", "Saturn in Leo", "Healthy rivalry, brainstorming, friction", "Resolved tension, avoidance, inner restlessness",
                    "Competing ideas stir creative friction today. Stay playful and focused on clarity instead of ego clashes.",
                    "Stepping back from needless noise frees your focus. Choose harmony where debate no longer serves.", "Five figures testing wooden staves in animated interplay."),
                CardSeed(6, "VI", "Six of Wands", "Jupiter in Leo", "Recognition, triumph, public confidence", "Private win, delayed praise, fragile pride",
                    "Your dedication earns well-deserved visibility. Accept appreciation graciously while keeping your compass steady.",
                    "Seek quiet self-validation rather than waiting for applause. Sustainable confidence grows from within.", "A garlanded rider moving forward through cheering emblems."),
                CardSeed(7, "VII", "Seven of Wands", "Mars in Leo", "Perseverance, standing ground, conviction", "Overwhelm, yielding ground, fatigue",
                    "Hold your earned position with calm conviction. Clarity of purpose keeps you steady amid competing demands.",
                    "Not every hill requires constant defense. Delegate or let go where exhaustion outweighs reward.", "A steadfast figure holding high ground with a single staff."),
                CardSeed(8, "VIII", "Eight of Wands", "Mercury in Sagittarius", "Swift movement, news, momentum", "Crossed wires, delays, rushed haste",
                    "Clear skies accelerate messages, plans, and breakthroughs. Respond nimbly while the wind fills your sails.",
                    "Slow down to prevent misread signals or hasty choices. Double-check crucial details before sending.", "Eight aligned staves soaring effortlessly across clear sky."),
                CardSeed(9, "IX", "Nine of Wands", "Moon in Sagittarius", "Resilience, last stretch, guarded wisdom", "Burnout, stubborn armor, dropping guard",
                    "You have weathered far more than you realize. Rest briefly, reinforce wise boundaries, and finish strong.",
                    "Lay down the shield where safety has returned. Ask for support instead of carrying every watch alone.", "A bandaged guardian leaning steadily beside a neat palisade."),
                CardSeed(10, "X", "Ten of Wands", "Saturn in Sagittarius", "Heavy load, duty, near completion", "Releasing burdens, delegating, relief",
                    "Commitments have stacked high right before the finish line. Prioritize ruthlessly so pride doesn't strain your shoulders.",
                    "Put down obligations that were never yours to carry. Lighter footing restores swift joy.", "A traveler carrying a bundled armload of ten staves toward town."),
                CardSeed(11, "Page", "Page of Wands", "Earth of Fire", "Curiosity, daring news, playful exploration", "Restless distraction, timid idea, mixed signal",
                    "Approach today like a spirited explorer. Fresh news or an inspired spark begs for curious experimentation.",
                    "Ground fleeting excitement into one tiny achievable experiment so momentum doesn't scatter.", "A bright messenger inspecting a freshly budding wand."),
                CardSeed(12, "Knight", "Knight of Wands", "Fire of Fire", "Passion, adventure, fearless drive", "Impulsiveness, flare-ups, unfinished chase",
                    "Move decisively toward what ignites your spirit. Channel vivid enthusiasm with a thoughtful destination in mind.",
                    "Temper sudden impulses before leaping blindly. Patience keeps brilliant fire from burning out early.", "A spirited rider charging beneath desert plumes."),
                CardSeed(13, "Queen", "Queen of Wands", "Water of Fire", "Magnetism, warmth, courageous poise", "Self-consciousness, jealousy, overstretched fire",
                    "Radiate authentic warmth and self-assured vision. Your presence naturally inspires confidence in those around you.",
                    "Reclaim your spark by honoring quiet rest instead of performing for approval.", "A regal figure holding a blooming wand beside a watchful black cat."),
                CardSeed(14, "King", "King of Wands", "Air of Fire", "Leadership, bold vision, mastery", "Impatience, overbearing tone, scattered aim",
                    "Direct your creative vision with mature strategy and generous encouragement. Others rally readily around clear purpose.",
                    "Lead through listening rather than insisting on speed. Measured wisdom deepens lasting impact.", "A visionary monarch seated beside salamander motifs.")
            )
        ),
        SuitSpec(
            TarotSuit.CUPS, "cups", "Water", "Water Signs", "Heart & Intuition",
            listOf(
                CardSeed(1, "I", "Ace of Cups", "Root of Water", "Emotional renewal, open heart, tender grace", "Guarded heart, drained feelings, quiet longing",
                    "An overflowing chalice invites compassion, love, and creative grace. Let yourself receive kindness without armor.",
                    "Tend first to the quiet ache within before pouring outward. Self-compassion reopens the spring.", "A radiant chalice brimming with five pure streams."),
                CardSeed(2, "II", "Two of Cups", "Venus in Cancer", "Mutual harmony, partnership, shared respect", "Miscommunication, slight imbalance, distance",
                    "Balanced affection and sincere understanding flourish between two hearts. Honor mutual respect and honest reciprocity.",
                    "Pause to clear unspoken assumptions before resentment settles. Alignment returns through gentle listening.", "Two figures exchanging cups beneath a winged caduceus."),
                CardSeed(3, "III", "Three of Cups", "Mercury in Cancer", "Friendship, shared joy, creative community", "Social fatigue, gossip, solo recharge",
                    "Celebrate life alongside trusted allies and kindred spirits. Shared laughter lifts every horizon lighter.",
                    "Step back from noisy circles to reconnect with genuine closeness and your own quiet peace.", "Three jubilant companions raising brimming golden goblets."),
                CardSeed(4, "IV", "Four of Cups", "Moon in Cancer", "Contemplation, apathy, overlooked gift", "Re-awakening, fresh openness, accepting help",
                    "Withdrawal can hide an unexpected blessing hovering nearby. Soften tunnel vision and notice quiet kindness.",
                    "Curiosity gently returns after a season of stillness. Reach gracefully for the new opportunity offered.", "A seated figure beneath a tree ignoring a glowing fourth cup."),
                CardSeed(5, "V", "Five of Cups", "Mars in Scorpio", "Grief, disappointment, tender mourning", "Acceptance, moving forward, seeing what remains",
                    "Honor what has spilled without overlooking the upright cups still behind you. Healing begins with honest tenderness.",
                    "The sharpest sorrow begins loosening its grip. Turn gently toward the living bridge awaiting ahead.", "A cloaked figure beside three tipped cups and two upright."),
                CardSeed(6, "VI", "Six of Cups", "Sun in Scorpio", "Nostalgia, innocence, gentle reunion", "Living in yesterday, releasing old longing",
                    "Warm memories or familiar kindness soothe the heart today. Approach relationships with simple sincerity.",
                    "Cherish the lesson of the past without remaining anchored inside it. Present joy awaits your presence.", "Two children sharing flower-filled goblets in a sunlit lane."),
                CardSeed(7, "VII", "Seven of Cups", "Venus in Scorpio", "Imagination, choices, dreamy allure", "Clarity, grounded choice, seeing illusion",
                    "A dazzling array of options floats before you. Separate soulful alignment from shimmering distractions before choosing.",
                    "The haze lifts around one realistic commitment. Commit calmly to what holds genuine substance.", "Seven luminous chalices hovering among silver clouds."),
                CardSeed(8, "VIII", "Eight of Cups", "Saturn in Pisces", "Walking away, deeper quest, quiet truth", "Lingering fear, drifting, hesitant return",
                    "Outgrowing what once satisfied marks quiet maturity. Turn toward what truly nourishes your evolving spirit.",
                    "Ask honestly whether staying reflects devotion or hesitation. Clarity grows once you name your deeper need.", "A traveler ascending misty hills away from eight stacked cups."),
                CardSeed(9, "IX", "Nine of Cups", "Jupiter in Pisces", "Wish fulfillment, gratitude, contentment", "Hollow victory, chasing more, inner craving",
                    "A season of heartfelt satisfaction arrives. Savor the simple blessings you have quietly earned.",
                    "Notice where perfectionism dims genuine joy. True abundance rests in gratitude right here.", "A content host seated before a curved arch of nine cups."),
                CardSeed(10, "X", "Ten of Cups", "Mars in Pisces", "Lasting harmony, emotional peace, belonging", "Unspoken friction, mismatched ideals",
                    "Radiant alignment touches home, heart, and chosen family. Cherish peaceful connection without rushing ahead.",
                    "Small honest adjustments restore warmth when ideals drift out of sync. Speak kindly from the center.", "A joyful family beneath a luminous arc of ten goblets."),
                CardSeed(11, "Page", "Page of Cups", "Earth of Water", "Tender surprise, poetic spark, intuition", "Moodiness, shy doubt, ignored hunch",
                    "Welcome playful wonder and subtle emotional messages today. A sweet surprise or creative hunch may surface.",
                    "Soothe wavering feelings gently instead of retreating behind silence. Express what matters simply.", "A gentle youth smiling at a small fish emerging from a cup."),
                CardSeed(12, "Knight", "Knight of Cups", "Fire of Water", "Romance, idealism, heartfelt invitation", "Over-idealizing, moody drift, mixed signals",
                    "Follow a gracious impulse guided by sincerity and poetic vision. Offer feelings clearly and thoughtfully.",
                    "Anchor romantic dreams inside reliable action so promises remain true beneath daylight.", "A calm rider gliding forward bearing a luminous cup."),
                CardSeed(13, "Queen", "Queen of Cups", "Water of Water", "Empathy, intuitive depth, calm sanctuary", "Emotional overflow, spongy boundaries",
                    "Hold space with serene emotional intelligence. Your compassionate gaze pierces straight to gentle truth.",
                    "Reclaim your shoreline if others' moods feel heavy. Quiet stillness restores your inner mirror.", "A tranquil queen gazing upon an ornate lidded chalice."),
                CardSeed(14, "King", "King of Cups", "Air of Water", "Emotional mastery, diplomacy, calm seas", "Bottled feeling, quiet detachment, sway",
                    "Steer steadily through emotional tides with balanced grace. Compassion paired with calm wisdom anchors everyone nearby.",
                    "Acknowledge subtle feelings rather than keeping every wave locked beneath a composed mask.", "A poised sovereign balanced on a throne amidst rolling seas.")
            )
        ),
        SuitSpec(
            TarotSuit.SWORDS, "swords", "Air", "Air Signs", "Mind & Truth",
            listOf(
                CardSeed(1, "I", "Ace of Swords", "Root of Air", "Breakthrough, sharp clarity, honest truth", "Mental fog, blunt words, clouded insight",
                    "A crisp beam of truth slices cleanly through uncertainty. Speak clearly and act from lucid discernment.",
                    "Wait until confusion settles before drawing final conclusions. Verify facts gently.", "An upright hand gripping a double-edged blade crowned with laurel."),
                CardSeed(2, "II", "Two of Swords", "Moon in Libra", "Stalemate, quiet truce, suspended choice", "Information overload, releasing denial",
                    "Holding two truths in temporary balance buys calm reflection. Remove the blindfold when your intuition settles.",
                    "The waiting window closes; a clear decision beckons even if imperfect.", "A blindfolded arbiter balancing crossed blades before calm tides."),
                CardSeed(3, "III", "Three of Swords", "Saturn in Libra", "Heartbreak, painful truth, sorrow", "Recovery, forgiveness, softening ache",
                    "A piercing realization invites honest grief rather than avoidance. Tears clear space for gentler healing.",
                    "The sharpest edge of sorrow is steadily dulling. Kindness toward yourself mends old cracks.", "A suspended heart pierced by three blades beneath soft rain."),
                CardSeed(4, "IV", "Four of Swords", "Jupiter in Libra", "Rest, sanctuary, mental recovery", "Restlessness, burnout, premature return",
                    "Honor a genuine pause before re-entering demanding currents. Still rest restores keen strategic thought.",
                    "Notice where fatigue disguises itself as urgency. Claim even ten quiet breaths to reset.", "A peaceful resting effigy beside three mounted blades."),
                CardSeed(5, "V", "Five of Swords", "Venus in Aquarius", "Hollow win, conflict, bruised pride", "Making amends, walking away, humility",
                    "Winning an argument at the cost of harmony leaves little joy. Choose wisdom and self-respect over scoring points.",
                    "Let old friction dissolve cleanly. Peace matters far more than proving who stood tallest.", "A figure gathering blades beneath restless slate clouds."),
                CardSeed(6, "VI", "Six of Swords", "Mercury in Aquarius", "Transition, calmer waters, gradual healing", "Unresolved baggage, reluctant crossing",
                    "You are gliding steadily from turbulent air toward calmer shores. Bring only the wisdom you need.",
                    "Pause to unpack lingering worries before assuming the voyage is stalled. Help is nearby.", "A ferryman guiding passengers gently across silver ripples."),
                CardSeed(7, "VII", "Seven of Swords", "Moon in Aquarius", "Strategy, discretion, quiet pivot", "Truth revealed, dropping pretense, self-honesty",
                    "Move cleverly and protect your energy with tact. Be candid with yourself about shortcuts versus integrity.",
                    "Honesty untangles more strain than evasion ever could. Lay plans squarely on the table.", "A solitary figure departing quietly bearing five upright blades."),
                CardSeed(8, "VIII", "Eight of Swords", "Jupiter in Gemini", "Limiting beliefs, feeling trapped, hesitation", "Liberation, fresh perspective, stepping free",
                    "The bonds around you feel tighter than they truly are. Shift one assumption and notice the open path waiting.",
                    "Self-imposed doubts are loosening rapidly. Walk forward with quiet confidence.", "A loosely bound figure framed by eight vertical blades."),
                CardSeed(9, "IX", "Nine of Swords", "Mars in Gemini", "Worry, sleepless thoughts, dread", "Light breaking, releasing anxiety, support",
                    "Late-night thoughts often magnify shadows past true scale. Share your worry with someone trusted or anchor to present fact.",
                    "Morning perspective shrinks the worst fears back to manageable size. Relief begins with candor.", "A restless sleeper seated upright beside nine horizontal blades."),
                CardSeed(10, "X", "Ten of Swords", "Sun in Gemini", "Final ending, exhaustion, rock bottom", "Recovery, slow rise, dawn after night",
                    "A painful cycle reaches absolute closure. Though heavy, the darkest hour cannot worsen—dawn glows along the horizon.",
                    "You are quietly rising past an old defeat. Keep taking small compassionate steps toward light.", "Ten blades aligned along a still figure beneath golden dawn."),
                CardSeed(11, "Page", "Page of Swords", "Earth of Air", "Curiosity, alert wit, candid inquiry", "Blunt haste, scattered rumors, guarded talk",
                    "Stay inquisitive, observant, and quick-minded today. Ask thoughtful questions before forming judgments.",
                    "Slow down swift reactions so sharp words don't bruise fragile trust. Verify before repeating.", "A vigilant youth holding a blade aloft against drifting clouds."),
                CardSeed(12, "Knight", "Knight of Swords", "Fire of Air", "Decisive action, sharp focus, direct momentum", "Tunnel vision, hasty clash, impatient rush",
                    "Slice through procrastination with brave, agile intellect. Keep empathy close as speed rises.",
                    "Pause briefly before charging ahead—listen for subtle nuances that refine your strategy.", "A brisk rider surging forward through swept twilight winds."),
                CardSeed(13, "Queen", "Queen of Swords", "Water of Air", "Clarity, crisp boundaries, compassionate truth", "Cold edge, guarded bitterness, over-critique",
                    "Pair luminous intellect with kind fairness. Speak honest boundaries calmly without apology or cruelty.",
                    "Soften razor-sharp critique toward yourself and others. Warmth deepens wisdom's reach.", "An upright sovereign raising a clear blade beneath crisp clouds."),
                CardSeed(14, "King", "King of Swords", "Air of Air", "Objectivity, ethical authority, keen judgment", "Detached rigidity, harsh logic, bias",
                    "Evaluate choices with serene impartiality and high ethical clarity. Reason illuminates the fairest path.",
                    "Balance sharp intellect with genuine heart so authority never turns distant or unfeeling.", "A composed monarch seated upon a carved stone throne.")
            )
        ),
        SuitSpec(
            TarotSuit.PENTACLES, "pentacles", "Earth", "Earth Signs", "Craft & Abundance",
            listOf(
                CardSeed(1, "I", "Ace of Pentacles", "Root of Earth", "Tangible seed, prosperity, grounded opening", "Missed timing, weak planning, hesitation",
                    "A fertile material opportunity appears in practical form. Plant steady effort into this promising foundation.",
                    "Check budget, timeline, and readiness before committing resources. Patient prep yields richer fruit.", "A luminous hand offering a golden engraved pentacle above a garden gate."),
                CardSeed(2, "II", "Two of Pentacles", "Jupiter in Capricorn", "Agility, juggling priorities, fluid grace", "Overcommitment, dropped rhythm, strain",
                    "Graceful rhythm keeps shifting responsibilities balanced today. Adapt lightly while protecting core essentials.",
                    "Simplify your plate before energy frays thin. One steady priority beats five hurried spins.", "A dancer weaving twin pentacles inside a flowing infinity ribbon."),
                CardSeed(3, "III", "Three of Pentacles", "Mars in Capricorn", "Collaboration, craftsmanship, shared mastery", "Misaligned roles, solo strain, overlooked detail",
                    "Thoughtful teamwork elevates every detail of your craft. Welcome constructive feedback and shared excellence.",
                    "Clarify expectations and responsibilities early so everyone builds toward the same blueprint.", "Artisans studying architectural plans inside a stone arch."),
                CardSeed(4, "IV", "Four of Pentacles", "Sun in Capricorn", "Security, stewardship, grounded savings", "Scarcity fear, hoarding, loosening grip",
                    "Sensible boundaries protect what you have patiently earned. Ground security while staying open to healthy flow.",
                    "Fear of loss may be tightening too hard around joy. Share modestly and trust sustainable abundance.", "A composed guardian cradling four golden coins beneath city towers."),
                CardSeed(5, "V", "Five of Pentacles", "Mercury in Taurus", "Temporary lack, isolation, seeking shelter", "Recovery, warming support, renewed hope",
                    "Even in sparse seasons, warm sanctuary shines closer than pride admits. Reach gently toward available support.",
                    "Slow steady warmth returns after a tight chapter. Rebuild finances and morale patiently.", "Two travelers crossing snow beside a glowing stained-glass window."),
                CardSeed(6, "VI", "Six of Pentacles", "Moon in Taurus", "Generosity, fair exchange, balanced support", "Strings attached, lopsided giving, debt",
                    "Balanced giving and receiving restore harmony across your circle. Accept assistance graciously or share what overflows.",
                    "Examine whether exchanges feel truly equal and unburdened. Clear boundaries protect kindness.", "A benefactor weighing fair measure with poised brass scales."),
                CardSeed(7, "VII", "Seven of Pentacles", "Saturn in Taurus", "Patience, harvest review, steady yield", "Impatience, second-guessing, stalled ROI",
                    "Step back to inspect the garden you have faithfully tended. Quiet patience allows slow roots to mature deeply.",
                    "Prune stagnant commitments and refocus care where real growth is already showing promise.", "A gardener pausing quietly beside a flourishing vine of seven coins."),
                CardSeed(8, "VIII", "Eight of Pentacles", "Sun in Virgo", "Apprenticeship, focused craft, refinement", "Perfectionism, rote fatigue, cutting corners",
                    "Devoted practice polishes skill into quiet mastery. Immerse wholeheartedly in steady, tactile improvement.",
                    "Lift your gaze from repetitive details to remember the larger craft you are shaping.", "An attentive artisan engraving eight gleaming pentacles in sequence."),
                CardSeed(9, "IX", "Nine of Pentacles", "Venus in Virgo", "Self-sufficiency, refined grace, serene wealth", "Overworking, restless luxury, hidden strain",
                    "Enjoy the cultivated serenity of your own diligent labor. Poise, grace, and independence flourish beautifully.",
                    "Pause long enough to actually inhabit the calm reward you worked hard to create.", "A poised figure standing amidst sunlit vines with a hooded falcon."),
                CardSeed(10, "X", "Ten of Pentacles", "Mercury in Virgo", "Legacy, lasting abundance, rooted kinship", "Shifting plans, family pressure, short focus",
                    "Build choices today with enduring warmth and generational grace. Security deepens when wisdom is shared.",
                    "Define legacy on your own honest terms rather than carrying inherited expectations silently.", "A flourishing courtyard filled with heirloom emblems and kinship."),
                CardSeed(11, "Page", "Page of Pentacles", "Earth of Earth", "Study, grounded dream, practical start", "Procrastination, distraction, fragile habit",
                    "Treat a new skill or financial goal like a prized seed. Small consistent habits unlock lasting potential.",
                    "Stop polishing the plan endlessly—begin with one humble, concrete action today.", "An earnest student admiring a gleaming coin in a quiet field."),
                CardSeed(12, "Knight", "Knight of Pentacles", "Fire of Earth", "Reliability, steady craft, unwavering pace", "Stubborn rut, slow hesitation, over-caution",
                    "Quiet consistency conquers what flashy sprints abandon. Keep one dependable promise to yourself today.",
                    "Add gentle curiosity so steady routines don't stiffen into uninspired repetition.", "A patient rider standing firm beside freshly plowed furrows."),
                CardSeed(13, "Queen", "Queen of Pentacles", "Water of Earth", "Warm stewardship, abundance, sanctuary", "Depleted caretaker, clutter, material worry",
                    "Create a cozy, practical sanctuary that nourishes both body and vision. Grounded tenderness makes everything thrive.",
                    "Offer yourself the same steady warmth and practical care you extend so easily to others.", "A serene queen cradling a coin amidst blooming garden bounty."),
                CardSeed(14, "King", "King of Pentacles", "Air of Earth", "Prosperity, wise stewardship, enduring stability", "Rigid materialism, controlling purse, complacency",
                    "Lead resources with generous patience, sharp discernment, and calm mastery. Lasting stability follows steady integrity.",
                    "Remember that true wealth serves living joy, curiosity, and peace rather than anxious control.", "A grounded sovereign amidst carved stone vines and golden coins.")
            )
        )
    )

    @DrawableRes
    private fun minorArcanaArtRes(suit: TarotSuit, rank: Int): Int? = when (suit) {
        TarotSuit.WANDS -> when (rank) {
            1 -> R.drawable.img_wands_01
            2 -> R.drawable.img_wands_02
            3 -> R.drawable.img_wands_03
            4 -> R.drawable.img_wands_04
            5 -> R.drawable.img_wands_05
            6 -> R.drawable.img_wands_06
            7 -> R.drawable.img_wands_07
            8 -> R.drawable.img_wands_08
            9 -> R.drawable.img_wands_09
            10 -> R.drawable.img_wands_10
            11 -> R.drawable.img_wands_11
            12 -> R.drawable.img_wands_12
            13 -> R.drawable.img_wands_13
            14 -> R.drawable.img_wands_14
            else -> null
        }
        TarotSuit.CUPS -> when (rank) {
            1 -> R.drawable.img_cups_01
            2 -> R.drawable.img_cups_02
            3 -> R.drawable.img_cups_03
            4 -> R.drawable.img_cups_04
            5 -> R.drawable.img_cups_05
            6 -> R.drawable.img_cups_06
            7 -> R.drawable.img_cups_07
            8 -> R.drawable.img_cups_08
            9 -> R.drawable.img_cups_09
            10 -> R.drawable.img_cups_10
            11 -> R.drawable.img_cups_11
            12 -> R.drawable.img_cups_12
            13 -> R.drawable.img_cups_13
            14 -> R.drawable.img_cups_14
            else -> null
        }
        TarotSuit.SWORDS -> when (rank) {
            1 -> R.drawable.img_swords_01
            2 -> R.drawable.img_swords_02
            3 -> R.drawable.img_swords_03
            4 -> R.drawable.img_swords_04
            5 -> R.drawable.img_swords_05
            6 -> R.drawable.img_swords_06
            7 -> R.drawable.img_swords_07
            8 -> R.drawable.img_swords_08
            9 -> R.drawable.img_swords_09
            10 -> R.drawable.img_swords_10
            11 -> R.drawable.img_swords_11
            12 -> R.drawable.img_swords_12
            13 -> R.drawable.img_swords_13
            14 -> R.drawable.img_swords_14
            else -> null
        }
        TarotSuit.PENTACLES -> when (rank) {
            1 -> R.drawable.img_pentacles_01
            2 -> R.drawable.img_pentacles_02
            3 -> R.drawable.img_pentacles_03
            4 -> R.drawable.img_pentacles_04
            5 -> R.drawable.img_pentacles_05
            6 -> R.drawable.img_pentacles_06
            7 -> R.drawable.img_pentacles_07
            8 -> R.drawable.img_pentacles_08
            9 -> R.drawable.img_pentacles_09
            10 -> R.drawable.img_pentacles_10
            11 -> R.drawable.img_pentacles_11
            12 -> R.drawable.img_pentacles_12
            13 -> R.drawable.img_pentacles_13
            14 -> R.drawable.img_pentacles_14
            else -> null
        }
        TarotSuit.MAJOR -> null
    }

    val cards: List<TarotCard> = suitSpecs.flatMap { spec ->
        spec.cards.map { seed ->
            TarotCard(
                id = "${spec.prefix}_${seed.rank.toString().padStart(2, '0')}",
                name = seed.title,
                numeral = seed.numeral,
                suit = spec.suit,
                element = spec.element,
                astrology = seed.astro,
                uprightKeywords = seed.upKey,
                reversedKeywords = seed.revKey,
                uprightMeaning = seed.upMeaning,
                reversedMeaning = seed.revMeaning,
                symbolism = seed.symbolism,
                rankIndex = seed.rank,
                bundledArtRes = minorArcanaArtRes(spec.suit, seed.rank)
            )
        }
    }
}
