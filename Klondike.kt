package com.solhelper.app.engine

import java.util.PriorityQueue

enum class Suit(val red: Boolean) { CLUBS(false), DIAMONDS(true), HEARTS(true), SPADES(false) }
enum class Rank(val value: Int) { A(1), TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7), EIGHT(8), NINE(9), TEN(10), J(11), Q(12), K(13) }
data class Card(val rank: Rank, val suit: Suit, val faceUp: Boolean = true) { val value get() = rank.value }
data class KlondikeState(val tableau: List<List<Card>>, val foundations: Map<Suit,List<Card>>, val stock: List<Card>, val waste: List<Card>, val drawCount: Int = 1) {
    fun validate(): String? {
        if (tableau.size != 7) return "يجب أن توجد سبعة أعمدة."
        if (Suit.entries.any { it !in foundations }) return "يجب توفير خانات الأساس الأربع."
        if (drawCount !in listOf(1,3)) return "عدد السحب يجب أن يكون 1 أو 3."
        val all = tableau.flatten() + foundations.values.flatten() + stock + waste
        if (all.size > 52 || all.map { it.rank to it.suit }.toSet().size != all.size) return "توزيع الأوراق يحتوي على تكرار أو أكثر من 52 ورقة."
        for (col in tableau) { var faceUpSeen=false; for (c in col) { if(c.faceUp) faceUpSeen=true else if(faceUpSeen) return "ورقة مخفية فوق ورقة مكشوفة." } }
        for ((s,p) in foundations) p.forEachIndexed { i,c -> if(c.suit!=s || c.value!=i+1) return "تسلسل الأساس غير صالح." }
        return null
    }
    fun key(): String = tableau.joinToString("|") { col -> col.joinToString(",") { "${it.rank.ordinal}:${it.suit.ordinal}:${it.faceUp}" } } + "#" + Suit.entries.joinToString { s -> foundations[s].orEmpty().joinToString(",") { "${it.rank.ordinal}" } } + "#" + stock.joinToString(",") { "${it.rank.ordinal}:${it.suit.ordinal}" } + "#" + waste.joinToString(",") { "${it.rank.ordinal}:${it.suit.ordinal}" }
    fun won() = foundations.values.sumOf { it.size } == 52
}
data class Move(val type: String, val from: Int = -1, val to: Int = -1, val index: Int = -1, val count: Int = 1)
object KlondikeSolver {
    fun legal(s: KlondikeState): List<Move> {
        val out= mutableListOf<Move>()
        fun fits(c:Card, col:List<Card>) = if(col.isEmpty()) c.rank==Rank.K else col.last().faceUp && col.last().value==c.value+1 && col.last().suit.red!=c.suit.red
        s.tableau.forEachIndexed { i,col -> col.forEachIndexed { j,c ->
            if(c.faceUp && col.drop(j).zipWithNext().all { (a,b)->a.value==b.value+1 && a.suit.red!=b.suit.red })
                s.tableau.forEachIndexed { k,dst -> if(i!=k && fits(c,dst)) out += Move("tableau",i,k,j,col.size-j) }
        }; col.lastOrNull()?.let { c -> if(c.value==(s.foundations[c.suit]?.size ?: 0)+1) out += Move("foundation",i) } }
        s.waste.lastOrNull()?.let { c -> s.tableau.forEachIndexed { i,col -> if(fits(c,col)) out+=Move("waste-tableau",to=i) }; if(c.value==(s.foundations[c.suit]?.size ?: 0)+1) out+=Move("waste-foundation") }
        if(s.stock.isNotEmpty()) out+=Move("draw",count=minOf(s.drawCount,s.stock.size)) else if(s.waste.isNotEmpty()) out+=Move("recycle")
        return out
    }
    fun apply(s:KlondikeState,m:Move):KlondikeState {
        val t=s.tableau.map { it.toMutableList() }; val f=s.foundations.mapValues { it.value.toMutableList() }.toMutableMap(); val stock=s.stock.toMutableList(); val waste=s.waste.toMutableList()
        when(m.type) {
            "tableau" -> { val seq=t[m.from].subList(m.index,t[m.from].size).toList(); repeat(m.count){t[m.from].removeAt(t[m.from].lastIndex)}; t[m.to].addAll(seq); if(t[m.from].lastOrNull()?.faceUp==false) t[m.from][t[m.from].lastIndex]=t[m.from].last().copy(faceUp=true) }
            "foundation" -> { val c=t[m.from].removeAt(t[m.from].lastIndex); f.getValue(c.suit).add(c); if(t[m.from].lastOrNull()?.faceUp==false) t[m.from][t[m.from].lastIndex]=t[m.from].last().copy(faceUp=true) }
            "waste-tableau" -> t[m.to].add(waste.removeAt(waste.lastIndex))
            "waste-foundation" -> { val c=waste.removeAt(waste.lastIndex); f.getValue(c.suit).add(c) }
            "draw" -> repeat(m.count){waste.add(stock.removeAt(0))}
            "recycle" -> { stock.addAll(waste.asReversed()); waste.clear() }
        }
        return KlondikeState(t.map{it.toList()},f.mapValues{it.value.toList()},stock,waste,s.drawCount)
    }
    data class Result(val solved:Boolean,val moves:List<Move>,val explored:Int,val reason:String)
    fun solve(initial:KlondikeState,maxNodes:Int=100_000):Result {
        initial.validate()?.let{return Result(false, emptyList(),0,it)}
        data class Node(val state:KlondikeState,val path:List<Move>,val score:Int)
        val q=PriorityQueue<Node>(compareBy<Node>{it.score}); val seen=hashSetOf(initial.key()); q.add(Node(initial, emptyList(),0)); var explored=0
        while(q.isNotEmpty() && explored<maxNodes){val n=q.remove(); explored++; if(n.state.won()) return Result(true,n.path,explored,"تم نقل الأوراق الـ52 إلى الأساس.")
            for(m in legal(n.state)){val next=apply(n.state,m); if(seen.add(next.key())) { if(next.won()) return Result(true,n.path+m,explored,"تم الفوز."); val reveal= if(m.type=="tableau" && n.state.tableau[m.from].getOrNull(m.index-1)?.faceUp==false) -30 else 0; val foundation=-(next.foundations.values.sumOf{it.size}); q.add(Node(next,n.path+m,n.path.size+1+reveal+foundation)) } }
        }
        return Result(false, emptyList(),explored,if(q.isEmpty()) "لم يُعثر على حل ضمن الحالات الممكنة." else "تجاوز البحث الحد المحدد؛ النتيجة غير حاسمة.")
    }
}
