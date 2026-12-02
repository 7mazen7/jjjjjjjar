"""Bounded best-first Klondike solver.

Searches only fully specified states. Unknown card identities cannot be guessed;
for an actual win proof, provide all 52 cards and a correctly calibrated stock order.
"""
from __future__ import annotations
import argparse, heapq, itertools, json
from pathlib import Path
from .game_state import GameState, SUITS

def state_key(state):
    d=state.to_dict()
    return json.dumps(d, sort_keys=True, separators=(",",":"))

def is_won(state):
    return sum(len(state.foundations[s]) for s in SUITS) == 52

def move_priority(state, move):
    # Lower is better. Revealing a hidden card is the strongest signal.
    typ=move["type"]
    if typ == "tableau_to_tableau":
        src=state.tableau[move["from_column"]]
        reveals = move["from_index"] > 0 and not src[move["from_index"]-1].face_up
        return 0 if reveals else 4
    if typ == "tableau_to_foundation":
        col=state.tableau[move["from_column"]]
        reveals=len(col)>1 and not col[-2].face_up
        return 1 if reveals else 3
    if typ in ("waste_to_foundation", "waste_to_tableau"): return 2
    if typ == "draw_stock": return 5
    return 6

def solve(initial: GameState, max_nodes=200000):
    """Return {solved, moves, explored, reason}; bounded best-first search."""
    if not isinstance(max_nodes, int) or max_nodes < 1:
        raise ValueError("max_nodes must be a positive integer")
    counter=itertools.count()
    start_key=state_key(initial)
    # priority, depth, stable tie-break, state, path
    queue=[(0,0,next(counter),initial,[])]
    visited={start_key}
    explored=0
    while queue and explored < max_nodes:
        _,depth,_,state,path=heapq.heappop(queue)
        explored += 1
        if is_won(state):
            return {"solved":True,"moves":path,"explored":explored,"reason":"all 52 cards moved to foundations"}
        moves=state.legal_moves()
        moves.sort(key=lambda m:(move_priority(state,m), m["type"]))
        for move in moves:
            try: nxt=state.apply(move)
            except (ValueError, KeyError, IndexError): continue
            key=state_key(nxt)
            if key in visited: continue
            visited.add(key)
            if is_won(nxt):
                return {"solved":True,"moves":path+[move],"explored":explored,"reason":"all 52 cards moved to foundations"}
            # Encourage revealing hidden cards and foundation progress; penalize waste cycling.
            priority=(depth+1)*1.0 + move_priority(state,move)*0.18
            priority -= sum(len(v) for v in nxt.foundations.values())*0.015
            heapq.heappush(queue,(priority,depth+1,next(counter),nxt,path+[move]))
    reason="node_limit_reached" if queue else "no_solution_in_reachable_states"
    return {"solved":False,"moves":[],"explored":explored,"reason":reason}

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument("state_json"); ap.add_argument("--max-nodes",type=int,default=200000)
    ap.add_argument("--output")
    a=ap.parse_args()
    state=GameState(**json.loads(Path(a.state_json).read_text(encoding="utf-8")))
    result=solve(state,a.max_nodes)
    rendered=json.dumps(result,ensure_ascii=False,indent=2)
    if a.output: Path(a.output).write_text(rendered+"\n",encoding="utf-8")
    print(rendered)
if __name__=="__main__": main()
