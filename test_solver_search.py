import unittest
from solver.game_state import GameState, SUITS, RANKS
from solver.search import solve, is_won

class SearchTests(unittest.TestCase):
    def test_recognizes_completed_game(self):
        foundations={s:[{"rank":r,"suit":s,"face_up":True} for r in RANKS] for s in SUITS}
        state=GameState([[] for _ in range(7)],foundations=foundations)
        result=solve(state,max_nodes=100)
        self.assertTrue(result["solved"])
        self.assertEqual(result["moves"],[])

    def test_does_not_claim_partial_state_is_won(self):
        state=GameState([[] for _ in range(7)])
        self.assertFalse(is_won(state))

if __name__=="__main__": unittest.main()

class SearchInputValidationTests(unittest.TestCase):
    def test_rejects_non_positive_node_limit(self):
        from solver.search import solve
        from solver.game_state import GameState
        state = GameState([[] for _ in range(7)])
        with self.assertRaises(ValueError):
            solve(state, 0)
