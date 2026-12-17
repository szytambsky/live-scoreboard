 ▐▛███▛█   Claude Code v2.1.352
▝▜██████▀  Opus 5.5 · Claude Pro
 ▝▝   ▝▝   ~/IdeaProjects/live-scoreboard


❯ Do first step of "Finish a match", from docs/plan.md. Start from an           
  up-to-date main, on a new branch feat/finish-match.                           
                                                                                
  My decisions are:                                                             
  - API: Match finishMatch(String home, String away)                            
  - It removes the match and returns its last snapshot, with the final score,   
  not 0-0.                                                                      
  - Reuse indexOf and MatchNotFoundException.                                   
  - No locks, start numbers or sorting yet.                                     
                                                                                
  first we start with adding finishMatch to the API                             

  Searched for 1 pattern, called ccd_turn 3 times, ran 3 shell commands (ctrl+o to expand)

⏺ Update(src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java)
  ⎿  Added 11 lines
      300              .isInstanceOf(MatchNotFoundException.class)
      301              .hasMessage("No match in progress with home team S
           pain and away team Brazil");
      302      }
      303 +                                                              
      304 +    @Test                                                     
      305 +    void should_remove_match_when_finished() {                
      306 +        board.startMatch("Mexico", "Canada");                 
      307 +        board.updateScore("Mexico", "Canada", 0, 5);          
      308 +                                                              
      309 +        Match finished = board.finishMatch("Mexico", "Canada")
          +;                                                             
      310 +                                                              
      311 +        assertThat(finished).isEqualTo(new Match("Mexico", "Ca
          +nada", 0, 5));                                                
      312 +        assertThat(board.getSummary()).isEmpty();             
      313 +    }                                                         
      314  }

⏺ Test written; running it to confirm Red.

  Called ccd_turn, ran 1 shell command (ctrl+o to expand)

⏺ I'm on the new branch feat/finish-match, made from an up-to-date main. The
  first test from step 4 of the plan, should_remove_match_when_finished, is
  written and fails (Red), as expected.

  Test (ScoreBoardTest.java:304
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:304))
  @Test
  void should_remove_match_when_finished() {
      board.startMatch("Mexico", "Canada");
      board.updateScore("Mexico", "Canada", 0, 5);

      Match finished = board.finishMatch("Mexico", "Canada");

      assertThat(finished).isEqualTo(new Match("Mexico", "Canada", 0, 5));
      assertThat(board.getSummary()).isEmpty();
  }
  The test sets the score to 0-5 before finishing the match. That way it fails
  if finishMatch returns a fresh 0-0 match instead of the last snapshot, which
  is your decision.

  Red output: it fails to compile, because finishMatch isn't on the API yet.
  ScoreBoardTest.java:[309,31] cannot find symbol
    symbol:   method finishMatch(java.lang.String,java.lang.String)
    location: variable board of type com.simplelibrary.scoreboard.ScoreBoard

  Planned minimal Green (not written yet):
  - ScoreBoard: add Match finishMatch(String home, String away);
  - InMemoryScoreBoard: build a new Match(home, away, 0, 0) only to validate and
    normalise the names. Then return matches.remove(indexOf(wanted));, which
    reuses indexOf and MatchNotFoundException.
  - Not included yet: locks, start numbers and sorting.
  - README.md: the finish operation will be documented in the Green commit.

  Shall I write that minimal code and run the full ./mvnw verify?

❯ Split ScoreBoardTest by operation                                             
  - StartMatchTest, UpdateScoreTest, GetSummaryTest, and MatchTest for the text 
  format.                                                                       
  - Only move tests. Don't change names, bodies or assertions. Still 49 tests.  
  - Put the new upcoming tests e.g. should_remove_match_when_finished from Step 
  4 below in FinishMatchTest.                                                   

  Called ccd_turn, ran 2 shell commands (ctrl+o to expand)

⏺ Baseline is 49 tests: 48 in ScoreBoardTest and 1 smoke test. Now splitting.

  Made 1 scratchpad edit +84, called ccd_turn (ctrl+o to expand)

⏺ Bash(D=src/test/java/com/simplelibrary/scoreboard && python3 -I
      <scratchpad>/split.py $D && cat
      $D/MatchTest.java $D/FinishMatch…)
  ⎿  GetSummaryTest 3
     StartMatchTest 10
     MatchTest 1
     … +60 lines (ctrl+o to expand)
  ⎿  Created src/test/java/com/simplelibrary/scoreboard/GetSummaryTest.java
     +39
       1 +package com.simplelibrary.scoreboard;                          
       2 +                                                               
       3 +import static org.assertj.core.api.Assertions.assertThat;      
       4 +import static org.assertj.core.api.Assertions.assertThatThrownB
         +y;                                                             
       5 +                                                               
       6 +import org.junit.jupiter.api.Test;                             
       7 +                                                               
       8 +import java.util.List;                                         
       9 +class GetSummaryTest {                                         
      10 +                                                               
      11 +    private final ScoreBoard board = ScoreBoard.inMemory();    
      12 +                                                               
      13 +    @Test                                                      
      14 +    void should_return_empty_summary_when_no_match_started() { 
      15 +        assertThat(board.getSummary()).isEmpty();              
      16 +    }                                                          
      17 +                                                               
      18 +    @Test                                                      
      19 +    void should_throw_when_caller_modifies_summary() {         
      20 +        Match started = board.startMatch("Mexico", "Canada");  
      21 +        Match other = new Match("Spain", "Brazil", 0, 0);      
      22 +        List<Match> summary = board.getSummary();              
      23 +                                                               
      24 +        assertThatThrownBy(() -> summary.add(other))           
      25 +            .isInstanceOf(UnsupportedOperationException.class);
      26 +        assertThatThrownBy(() -> summary.remove(started))      
      27 +            .isInstanceOf(UnsupportedOperationException.class);
      28 +    }                                                          
      29 +                                                               
      30 +    @Test                                                      
      31 +    void should_keep_returned_summary_unchanged_when_board_chan
         +ges_later() {                                                  
      32 +        Match first = board.startMatch("Mexico", "Canada");    
      33 +        List<Match> summary = board.getSummary();              
      34 +                                                               
      35 +        board.startMatch("Spain", "Brazil");                   
      36 +                                                               
      37 +        assertThat(summary).containsExactly(first);            
      38 +    }                                                          
      39 +}                                                              
  ⎿  Created src/test/java/com/simplelibrary/scoreboard/StartMatchTest.java
     +117
        1 +package com.simplelibrary.scoreboard;                         
        2 +                                                              
        3 +import static org.assertj.core.api.Assertions.assertThat;     
        4 +import static org.assertj.core.api.Assertions.assertThatIllega
          +lArgumentException;                                           
        5 +import static org.assertj.core.api.Assertions.assertThatThrown
          +By;                                                           
        6 +                                                              
        7 +import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlay
          +ingException;                                                 
        8 +import org.junit.jupiter.api.Test;                            
        9 +import org.junit.jupiter.params.ParameterizedTest;            
       10 +import org.junit.jupiter.params.provider.CsvSource;           
       11 +import org.junit.jupiter.params.provider.ValueSource;         
       12 +class StartMatchTest {                                        
       13 +                                                              
       14 +    private final ScoreBoard board = ScoreBoard.inMemory();   
       15 +                                                              
       16 +    @Test                                                     
       17 +    void should_list_match_at_0_0_when_match_started() {      
       18 +        Match started = board.startMatch("Mexico", "Canada"); 
       19 +                                                              
       20 +        assertThat(started).isEqualTo(new Match("Mexico", "Can
          +ada", 0, 0));                                                 
       21 +        assertThat(board.getSummary()).containsExactly(started
          +);                                                            
       22 +    }                                                         
       23 +                                                              
       24 +    @Test                                                     
       25 +    void should_strip_whitespace_when_team_name_is_padded() { 
       26 +        Match started = board.startMatch("  Mexico", "Canada  
          +");                                                           
       27 +                                                              
       28 +        assertThat(started).isEqualTo(new Match("Mexico", "Can
          +ada", 0, 0));                                                 
       29 +    }                                                         
       30 +                                                              
       31 +    @Test                                                     
       32 +    void should_throw_illegal_argument_when_starting_with_null
          +_team_name() {                                                
       33 +        assertThatIllegalArgumentException().isThrownBy(() -> 
          +board.startMatch(null, "Canada"));                            
       34 +        assertThatIllegalArgumentException().isThrownBy(() -> 
          +board.startMatch("Mexico", null));                            
       35 +    }                                                         
       36 +                                                              
       37 +    @ParameterizedTest                                        
       38 +    @ValueSource(strings = {"", "   "})                       
       39 +    void should_throw_illegal_argument_when_starting_with_blan
          +k_team_name(String blank) {                                   
       40 +        assertThatIllegalArgumentException().isThrownBy(() -> 
          +board.startMatch(blank, "Canada"));                           
     … +77 lines (ctrl+o to expand)
  ⎿  Created src/test/java/com/simplelibrary/scoreboard/MatchTest.java +18
       1 +package com.simplelibrary.scoreboard;                          
       2 +                                                               
       3 +import static org.assertj.core.api.Assertions.assertThat;      
       4 +                                                               
       5 +import org.junit.jupiter.params.ParameterizedTest;             
       6 +import org.junit.jupiter.params.provider.CsvSource;            
       7 +class MatchTest {                                              
       8 +                                                               
       9 +    @ParameterizedTest                                         
      10 +    @CsvSource({                                               
      11 +        "uruguay, ITALY, 6, 6, Uruguay 6 – Italy 6",           
      12 +        "Spain, Brazil, 10, 2, Spain 10 – Brazil 2"            
      13 +    })                                                         
      14 +    void should_format_match_like_brief_when_converted_to_strin
         +g(                                                             
      15 +        String home, String away, int homeScore, int awayScore,
         + String expected) {                                            
      16 +        assertThat(new Match(home, away, homeScore, awayScore))
         +.hasToString(expected);                                        
      17 +    }                                                          
      18 +}                                                              
  ⎿  Created
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +20
       1 +package com.simplelibrary.scoreboard;                          
       2 +                                                               
       3 +import static org.assertj.core.api.Assertions.assertThat;      
       4 +                                                               
       5 +import org.junit.jupiter.api.Test;                             
       6 +class FinishMatchTest {                                        
       7 +                                                               
       8 +    private final ScoreBoard board = ScoreBoard.inMemory();    
       9 +                                                               
      10 +    @Test                                                      
      11 +    void should_remove_match_when_finished() {                 
      12 +        board.startMatch("Mexico", "Canada");                  
      13 +        board.updateScore("Mexico", "Canada", 0, 5);           
      14 +                                                               
      15 +        Match finished = board.finishMatch("Mexico", "Canada");
      16 +                                                               
      17 +        assertThat(finished).isEqualTo(new Match("Mexico", "Can
         +ada", 0, 5));                                                  
      18 +        assertThat(board.getSummary()).isEmpty();              
      19 +    }                                                          
      20 +}                                                              
  ⎿  Created
     src/test/java/com/simplelibrary/scoreboard/UpdateScoreTest.java +160
        1 +package com.simplelibrary.scoreboard;                         
        2 +                                                              
        3 +import static org.assertj.core.api.Assertions.assertThat;     
        4 +import static org.assertj.core.api.Assertions.assertThatIllega
          +lArgumentException;                                           
        5 +import static org.assertj.core.api.Assertions.assertThatThrown
          +By;                                                           
        6 +                                                              
        7 +import com.simplelibrary.scoreboard.exceptions.MatchNotFoundEx
          +ception;                                                      
        8 +import org.junit.jupiter.api.Test;                            
        9 +import org.junit.jupiter.params.ParameterizedTest;            
       10 +import org.junit.jupiter.params.provider.CsvSource;           
       11 +import org.junit.jupiter.params.provider.ValueSource;         
       12 +class UpdateScoreTest {                                       
       13 +                                                              
       14 +    private final ScoreBoard board = ScoreBoard.inMemory();   
       15 +                                                              
       16 +    @Test                                                     
       17 +    void should_show_new_score_when_score_updated() {         
       18 +        board.startMatch("Mexico", "Canada");                 
       19 +        Match other = board.startMatch("Spain", "Brazil");    
       20 +                                                              
       21 +        Match updated = board.updateScore("Mexico", "Canada", 
          +0, 5);                                                        
       22 +                                                              
       23 +        assertThat(updated).isEqualTo(new Match("Mexico", "Can
          +ada", 0, 5));                                                 
       24 +        assertThat(board.getSummary()).containsExactly(updated
          +, other);                                                     
       25 +    }                                                         
       26 +                                                              
       27 +    @ParameterizedTest                                        
       28 +    @CsvSource({                                              
       29 +        "mexico, Canada",                                     
       30 +        "Mexico, CANADA",                                     
       31 +        "' Mexico ', Canada",                                 
       32 +        "Mexico, ' Canada '"                                  
       33 +    })                                                        
       34 +    void should_update_match_when_name_has_different_case_or_p
          +adding(String home, String away) {                            
       35 +        board.startMatch("Mexico", "Canada");                 
       36 +                                                              
       37 +        board.updateScore(home, away, 0, 5);                  
       38 +                                                              
       39 +        assertThat(board.getSummary()).containsExactly(new Mat
          +ch("Mexico", "Canada", 0, 5));                                
       40 +    }                                                         
     … +120 lines (ctrl+o to expand)

⏺ The class header needs a blank line above it. Fixing the script and running it
  again:

  Ran 1 shell command · 1 failed (ctrl+o to expand)

⏺ The only local change in ScoreBoardTest is the Red test, which is now in
  FinishMatchTest. Before deleting the file, I'll check that every method was
  copied word for word:

⏺ Bash(cd ~/IdeaProjects/live-scoreboard/src/test/java/com/simplelib
      rary/scoreboard && python3 -I - <<'EOF'
      import re, pathlib…)
  ⎿  27 methods, each found verbatim in exactly one file
     D  src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     ?? src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java
     … +4 lines (ctrl+o to expand)
  ⎿  Deleted src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     -314
        1 -package com.simplelibrary.scoreboard;                         
        2 -                                                              
        3 -import static org.assertj.core.api.Assertions.assertThat;     
        4 -import static org.assertj.core.api.Assertions.assertThatIllega
          -lArgumentException;                                           
        5 -import static org.assertj.core.api.Assertions.assertThatThrown
          -By;                                                           
        6 -                                                              
        7 -import com.simplelibrary.scoreboard.exceptions.MatchNotFoundEx
          -ception;                                                      
        8 -import com.simplelibrary.scoreboard.exceptions.TeamAlreadyPlay
          -ingException;                                                 
        9 -import org.junit.jupiter.api.Test;                            
       10 -import org.junit.jupiter.params.ParameterizedTest;            
       11 -import org.junit.jupiter.params.provider.CsvSource;           
       12 -import org.junit.jupiter.params.provider.ValueSource;         
       13 -                                                              
       14 -import java.util.List;                                        
       15 -                                                              
       16 -class ScoreBoardTest {                                        
       17 -                                                              
       18 -    private final ScoreBoard board = ScoreBoard.inMemory();   
       19 -                                                              
       20 -    @Test                                                     
       21 -    void should_return_empty_summary_when_no_match_started() {
       22 -        assertThat(board.getSummary()).isEmpty();             
       23 -    }                                                         
       24 -                                                              
       25 -    @Test                                                     
       26 -    void should_list_match_at_0_0_when_match_started() {      
       27 -        Match started = board.startMatch("Mexico", "Canada"); 
       28 -                                                              
       29 -        assertThat(started).isEqualTo(new Match("Mexico", "Can
          -ada", 0, 0));                                                 
       30 -        assertThat(board.getSummary()).containsExactly(started
          -);                                                            
       31 -    }                                                         
       32 -                                                              
       33 -    @Test                                                     
       34 -    void should_strip_whitespace_when_team_name_is_padded() { 
       35 -        Match started = board.startMatch("  Mexico", "Canada  
          -");                                                           
       36 -                                                              
       37 -        assertThat(started).isEqualTo(new Match("Mexico", "Can
          -ada", 0, 0));                                                 
       38 -    }                                                         
       39 -                                                              
       40 -    @Test                                                     
     … +274 lines (ctrl+o to expand)

⏺ All 27 methods moved verbatim: 26 existing ones plus the Red test. Now the
  count. FinishMatchTest won't compile yet, so I'll move it aside for this run
  and put it back afterwards.

  Called ccd_turn, ran 1 shell command (ctrl+o to expand)

⏺ I split ScoreBoardTest by operation and deleted it. No test names, bodies or
  assertions changed, and the moved tests still come to 49, all passing.

  ┌────────────────────────────────────────────────┬─────────┬───────────────┐
  │                                                │         │  Runs (with   │
  │                     Class                      │ Methods │ parameterised │
  │                                                │         │     cases)    │
  ├────────────────────────────────────────────────┼─────────┼───────────────┤
  │ StartMatchTest (src/test/java/com/simplelibrar │ 10      │ 23            │
  │ y/scoreboard/StartMatchTest.java)              │         │               │
  ├────────────────────────────────────────────────┼─────────┼───────────────┤
  │ UpdateScoreTest (src/test/java/com/simplelibra │ 12      │ 20            │
  │ ry/scoreboard/UpdateScoreTest.java)            │         │               │
  ├────────────────────────────────────────────────┼─────────┼───────────────┤
  │ GetSummaryTest (src/test/java/com/simplelibrar │ 3       │ 3             │
  │ y/scoreboard/GetSummaryTest.java)              │         │               │
  ├────────────────────────────────────────────────┼─────────┼───────────────┤
  │ MatchTest (src/test/java/com/simplelibrary/sco │ 1       │ 2             │
  │ reboard/MatchTest.java)                        │         │               │
  ├────────────────────────────────────────────────┼─────────┼───────────────┤
  │ BuildSmokeTest (untouched)                     │ 1       │ 1             │
  ├────────────────────────────────────────────────┼─────────┼───────────────┤
  │ Total                                          │         │ 49            │
  └────────────────────────────────────────────────┴─────────┴───────────────┘

  - Moved word for word: a script confirmed that each of the 26 old methods
    appears unchanged in exactly one new class.
  - Imports and board field: each class imports only what it uses. Every class
    except MatchTest keeps the same board field; MatchTest doesn't use it.
  - Two placements to confirm: should_list_match_at_0_0_when_match_started is in
    StartMatchTest, following roadmap step 2. Both summary-snapshot tests (D5)
    are in GetSummaryTest.
  - FinishMatchTest 
    (src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java): it holds
    should_remove_match_when_finished and is still Red, failing to compile
    because finishMatch doesn't exist yet.
  - How I counted: while FinishMatchTest exists, the test sources can't compile.
    So I moved it aside for the count and put it back afterwards. I haven't run
    ./mvnw verify on the split yet.

  D2 says Red is never committed, so the split can't go into the same commit as
  FinishMatchTest. My suggestion: commit only the split now, as a test: commit
  after a green ./mvnw verify, and leave FinishMatchTest uncommitted until its
  Green commit.

  Shall I run ./mvnw verify without FinishMatchTest and then commit the split on
  feat/finish-match?

❯ I already committed the split so skip that. FinishMatchTest is staged and     
  still Red after ./mvnw verify.                                                
                                                                                
  Now what to do                                                                
  1. docs(plan): add finishMatch to the API shape.                              
  2. Test 1, should_remove_match_when_finished. Before the Green, extend it:    
  start a second match, finish only the first one, and expect the second one to 
  stay in getSummary(). Show me that it is still Red.                           
     Green: finishMatch removes the match found by indexOf and returns its last 
  snapshot. Same commit: README status line and usage example, and the          
  checklist tick.                                                               
  3. Then guard tests 2-7 from my previous prompt, one commit each, each proven 
  to fail in a scratch copy.                                                    
                                                                                
  Stop and ask me if test 1 passes right away, a guard fails, verify or JaCoCo  
  fails, or an existing assertion would have to change. Don't push.             
                                                                                
  After the last test, stop and show me the table, the final                    
  InMemoryScoreBoard.java, and any gaps or refactor ideas.                      

  Called ccd_turn, ran 2 shell commands (ctrl+o to expand)

⏺ Commits use the score-update scope and tick the checklist in each guard
  commit, so I'll follow that with finish-match. Next, the plan.

  Called ccd_turn (ctrl+o to expand)

⏺ Update(docs/plan.md)
  ⎿  Added 1 line
      90      static ScoreBoard inMemory() { return new InMemoryScoreBoar
          d(); }
      91      Match startMatch(String home, String away);
      92      Match updateScore(String home, String away, int homeScore,
          int awayScore);
      93 +    Match finishMatch(String home, String away);               
      94      List<Match> getSummary();
      95      /* ... */
      96  }

  Ran 1 shell command (ctrl+o to expand)

⏺ Plan committed. Next, extending test 1 with a second match.

  Called ccd_turn (ctrl+o to expand)

⏺ Update(src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java)
  ⎿  Added 2 lines, removed 1 line
      11      @Test
      12      void should_remove_match_when_finished() {
      13          board.startMatch("Mexico", "Canada");
      14 +        Match other = board.startMatch("Spain", "Brazil");     
      15          board.updateScore("Mexico", "Canada", 0, 5);
      16 
      17          Match finished = board.finishMatch("Mexico", "Canada");
      18 
      19          assertThat(finished).isEqualTo(new Match("Mexico", "Can
          ada", 0, 5));
      19 -        assertThat(board.getSummary()).isEmpty();              
      20 +        assertThat(board.getSummary()).containsExactly(other); 
      21      }
      22  }

  Ran 1 shell command (ctrl+o to expand)

⏺ The extended test is still Red: finishMatch doesn't exist
  (FinishMatchTest.java:[17,31] cannot find symbol). Now the Green.

  Called ccd_turn (ctrl+o to expand)

⏺ Update(src/main/java/com/simplelibrary/scoreboard/ScoreBoard.java)  ⎿  Added 2 lines
      12 
      13      Match updateScore(String home, String away, int homeScore, 
          int awayScore);
      14 
      15 +    Match finishMatch(String home, String away);               
      16 +                                                               
      17      List<Match> getSummary();
      18  }

⏺ Update(src/main/java/com/simplelibrary/scoreboard/InMemoryScoreBoard.java)
  ⎿  Added 6 lines
      45      }
      46 
      47      @Override
      48 +    public Match finishMatch(String home, String away) {       
      49 +        Match wanted = new Match(home, away, 0, 0);            
      50 +        return matches.remove(indexOf(wanted));                
      51 +    }                                                          
      52 +                                                               
      53 +    @Override                                                  
      54      public List<Match> getSummary() {
      55          return List.copyOf(matches);
      56      }

  Ran 1 shell command (ctrl+o to expand)

⏺ Green: 50 tests pass and coverage is still 100% for lines and branches. Now
  the README and checklist for the same commit.

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)
  ⎿  diff --git a/README.md b/README.md
     index bd3ffe0..85a2a1f 100644
     --- a/README.md
     … +33 lines (ctrl+o to expand)
  ⎿  Updated README.md +4 -1
      3  A small Java library that keeps the scores of football matches w
         hile they are being played.
      4  You can start a match, update its score, finish it, and get a so
         rted summary of the matches in progress.
      5 
      6 -> **Status:** in progress. You can start a match, update its sco
        -re and get the summary. Not built yet: finishing a match, sortin
        -g and thread safety; this page already describes them. Progress:
        - [QA checklist](docs/QA-checklist.md).                          
      6 +> **Status:** in progress. You can start a match, update its sco
        +re, finish it and get the summary. Not built yet: sorting and th
        +read safety; this page already describes them. Progress: [QA che
        +cklist](docs/QA-checklist.md).                                  
      7 
      8  ## Build and test
      9 
     ...
      28  // System.out.println(updated); // Mexico 0 – Canada 5
      29 
      30  List<Match> summary = board.getSummary(); // contains the updat
          ed match
      31 +                                                               
      32 +Match finished = board.finishMatch("Mexico", "Canada"); // remo
         +ves it and returns the final score                             
      33 +// System.out.println(finished); // Mexico 0 – Canada 5        
      34  ```
      35 
      36  ## Assumptions
  ⎿  Updated docs/QA-checklist.md +1 -1
      35    - [x] `should_update_only_that_match_when_it_was_not_started_
          first`
      36    - [x] `should_show_normalised_names_when_match_not_found`
      37  - [ ] **4. Finish a match**
      38 -  - [ ] `should_remove_match_when_finished`                    
      38 +  - [x] `should_remove_match_when_finished`                    
      39    - [ ] `should_finish_match_when_name_has_different_case_or_pa
          dding`
      40    - [ ] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`
      41    - [ ] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`

  Ran 1 shell command (ctrl+o to expand)

⏺ I'm adding the guard tests one at a time, checking each against the real code
  and against a scratch copy with finishMatch broken, then running verify and
  committing. I'll set up a small helper for the scratch step first. · summary

  Called ccd_turn, ran 1 shell command (ctrl+o to expand)

⏺ Guard test 2: case and padding.

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)
  ⎿  real tree exit=0
     tests="4" errors="0" failures="0"
     == mutated finishMatch in scratch copy ==
     … +18 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +18
       3  import static org.assertj.core.api.Assertions.assertThat;
       4 
       5  import org.junit.jupiter.api.Test;
       6 +import org.junit.jupiter.params.ParameterizedTest;             
       7 +import org.junit.jupiter.params.provider.CsvSource;            
       8 
       9  class FinishMatchTest {
      10 
     ...
      21          assertThat(finished).isEqualTo(new Match("Mexico", "Can
          ada", 0, 5));
      22          assertThat(board.getSummary()).containsExactly(other);
      23      }
      24 +                                                               
      25 +    @ParameterizedTest                                         
      26 +    @CsvSource({                                               
      27 +        "mexico, Canada",                                      
      28 +        "Mexico, CANADA",                                      
      29 +        "' Mexico ', Canada",                                  
      30 +        "Mexico, ' Canada '"                                   
      31 +    })                                                         
      32 +    void should_finish_match_when_name_has_different_case_or_pa
         +dding(String home, String away) {                              
      33 +        board.startMatch("Mexico", "Canada");                  
      34 +                                                               
      35 +        Match finished = board.finishMatch(home, away);        
      36 +                                                               
      37 +        assertThat(finished).isEqualTo(new Match("Mexico", "Can
         +ada", 0, 0));                                                  
      38 +        assertThat(board.getSummary()).isEmpty();              
      39 +    }                                                          
      40  }

⏺ Guard test 2 passes on the real code (4 cases) and fails on all 4 in the
  scratch copy, where finishMatch compares the raw names. Next: verify, tick,
  commit.

⏺ Bash(SP=<scratchpad> && cat >
      $SP/commit-guard.sh <<'EOF'
      #!/bin/bash…)
  ⎿  verify OK (JaCoCo check included), 54 tests
     1ac8f14 test(finish-match): finish a match when names differ in case o
     r padding
     … +4 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      36    - [x] `should_show_normalised_names_when_match_not_found`
      37  - [ ] **4. Finish a match**
      38    - [x] `should_remove_match_when_finished`
      39 -  - [ ] `should_finish_match_when_name_has_different_case_or_pa
         -dding`                                                         
      39 +  - [x] `should_finish_match_when_name_has_different_case_or_pa
         +dding`                                                         
      40    - [ ] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`
      41    - [ ] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      42    - [ ] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`

⏺ Guard test 2 committed. Now guard test 3: null names.

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)
  ⎿  tests="1" errors="0" failures="0" (real tree)
     == mutated finishMatch in scratch copy ==
         public Match finishMatch(String home, String away) {
     … +18 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +13
      1  package com.simplelibrary.scoreboard;
      2 
      3  import static org.assertj.core.api.Assertions.assertThat;
      4 +import static org.assertj.core.api.Assertions.assertThatIllegalA
        +rgumentException;                                               
      5 
      6  import org.junit.jupiter.api.Test;
      7  import org.junit.jupiter.params.ParameterizedTest;
     ...
      38          assertThat(finished).isEqualTo(new Match("Mexico", "Can
          ada", 0, 0));
      39          assertThat(board.getSummary()).isEmpty();
      40      }
      41 +                                                               
      42 +    @Test                                                      
      43 +    void should_throw_illegal_argument_when_finishing_with_null
         +_team_name() {                                                 
      44 +        board.startMatch("Mexico", "Canada");                  
      45 +                                                               
      46 +        assertThatIllegalArgumentException()                   
      47 +            .isThrownBy(() -> board.finishMatch(null, "Canada")
         +)                                                              
      48 +            .withMessage("Team names must not be null");       
      49 +        assertThatIllegalArgumentException()                   
      50 +            .isThrownBy(() -> board.finishMatch("Mexico", null)
         +)                                                              
      51 +            .withMessage("Team names must not be null");       
      52 +    }                                                          
      53  }

⏺ Guard test 3 passes on the real code and fails in the scratch copy, which
  throws MatchNotFoundException instead of IllegalArgumentException. Committing:

⏺ Bash(<scratchpad>/commit-guard.sh
      should_throw_illegal_argument_when_finishing_with_null_team_name
      "test(finish-match): guard ag…)
  ⎿  verify OK (JaCoCo check included), 55 tests
     a37d5e5 test(finish-match): guard against null team names
      docs/QA-checklist.md                                        |  2 +-
     … +3 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      37  - [ ] **4. Finish a match**
      38    - [x] `should_remove_match_when_finished`
      39    - [x] `should_finish_match_when_name_has_different_case_or_pa
          dding`
      40 -  - [ ] `should_throw_illegal_argument_when_finishing_with_null
         -_team_name`                                                    
      40 +  - [x] `should_throw_illegal_argument_when_finishing_with_null
         +_team_name`                                                    
      41    - [ ] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      42    - [ ] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`
      43    - [ ] `should_throw_match_not_found_when_finishing_unknown_ma
          tch`

⏺ Guard test 4: blank names.

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)
  ⎿  tests="2" errors="0" failures="0" (real tree)
     == scratch run of FinishMatchTest#should_throw_illegal_argument_when_f
     inishing_with_blank_team_name ==
     … +15 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +14
       6  import org.junit.jupiter.api.Test;
       7  import org.junit.jupiter.params.ParameterizedTest;
       8  import org.junit.jupiter.params.provider.CsvSource;
       9 +import org.junit.jupiter.params.provider.ValueSource;          
      10 
      11  class FinishMatchTest {
      12 
     ...
      51              .isThrownBy(() -> board.finishMatch("Mexico", null)
          )
      52              .withMessage("Team names must not be null");
      53      }
      54 +                                                               
      55 +    @ParameterizedTest                                         
      56 +    @ValueSource(strings = {"", "   "})                        
      57 +    void should_throw_illegal_argument_when_finishing_with_blan
         +k_team_name(String blank) {                                    
      58 +        board.startMatch("Mexico", "Canada");                  
      59 +                                                               
      60 +        assertThatIllegalArgumentException()                   
      61 +            .isThrownBy(() -> board.finishMatch(blank, "Canada"
         +))                                                             
      62 +            .withMessage("Team names must not be blank");      
      63 +        assertThatIllegalArgumentException()                   
      64 +            .isThrownBy(() -> board.finishMatch("Mexico", blank
         +))                                                             
      65 +            .withMessage("Team names must not be blank");      
      66 +    }                                                          
      67  }

⏺ Bash(<scratchpad>/commit-guard.sh
      should_throw_illegal_argument_when_finishing_with_blank_team_name
      "test(finish-match): guard a…)
  ⎿  verify OK (JaCoCo check included), 57 tests
     f515de7 test(finish-match): guard against blank team names
      docs/QA-checklist.md                                       |  2 +-
     … +3 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      38    - [x] `should_remove_match_when_finished`
      39    - [x] `should_finish_match_when_name_has_different_case_or_pa
          dding`
      40    - [x] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`
      41 -  - [ ] `should_throw_illegal_argument_when_finishing_with_blan
         -k_team_name`                                                   
      41 +  - [x] `should_throw_illegal_argument_when_finishing_with_blan
         +k_team_name`                                                   
      42    - [ ] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`
      43    - [ ] `should_throw_match_not_found_when_finishing_unknown_ma
          tch`
      44    - [ ] `should_allow_rematch_when_previous_match_finished`

⏺ Guard test 4 committed: it passes 2/2 on the real code and fails 2/2 in
  scratch. Now guard test 5: the same team on both sides.

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)
  ⎿  tests="1" errors="0" failures="0" (real tree)
     == scratch run of FinishMatchTest#should_throw_illegal_argument_when_f
     inishing_with_same_team_on_both_sides ==
     … +8 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +12
      64              .isThrownBy(() -> board.finishMatch("Mexico", blank
          ))
      65              .withMessage("Team names must not be blank");
      66      }
      67 +                                                               
      68 +    @Test                                                      
      69 +    void should_throw_illegal_argument_when_finishing_with_same
         +_team_on_both_sides() {                                        
      70 +        board.startMatch("Mexico", "Canada");                  
      71 +                                                               
      72 +        assertThatIllegalArgumentException()                   
      73 +            .isThrownBy(() -> board.finishMatch("Mexico", "Mexi
         +co"))                                                          
      74 +            .withMessage("A team cannot play against itself"); 
      75 +        assertThatIllegalArgumentException()                   
      76 +            .isThrownBy(() -> board.finishMatch("Mexico", " mex
         +ico "))                                                        
      77 +            .withMessage("A team cannot play against itself"); 
      78 +    }                                                          
      79  }

⏺ Bash(<scratchpad>/commit-guard.sh
      should_throw_illegal_argument_when_finishing_with_same_team_on_both_sides
      "test(finish-match):…)
  ⎿  verify OK (JaCoCo check included), 58 tests
     730aeba test(finish-match): guard against the same team on both sides
      docs/QA-checklist.md                                         |  2 +-
     … +3 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      39    - [x] `should_finish_match_when_name_has_different_case_or_pa
          dding`
      40    - [x] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`
      41    - [x] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      42 -  - [ ] `should_throw_illegal_argument_when_finishing_with_same
         -_team_on_both_sides`                                           
      42 +  - [x] `should_throw_illegal_argument_when_finishing_with_same
         +_team_on_both_sides`                                           
      43    - [ ] `should_throw_match_not_found_when_finishing_unknown_ma
          tch`
      44    - [ ] `should_allow_rematch_when_previous_match_finished`
      45  - [ ] **5. Ordering by total score**

⏺ Guard tests 2–5 are committed. Next is test 6, an unknown match. In the
  scratch copy, finishMatch will silently do nothing when the match isn't found.

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)
  ⎿  package com.simplelibrary.scoreboard;

     import static org.assertj.core.api.Assertions.assertThat;
     … +25 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +16
       2 
       3  import static org.assertj.core.api.Assertions.assertThat;
       4  import static org.assertj.core.api.Assertions.assertThatIllegal
          ArgumentException;
       5 +import static org.assertj.core.api.Assertions.assertThatThrownB
         +y;                                                             
       6 
       7 +import com.simplelibrary.scoreboard.exceptions.MatchNotFoundExc
         +eption;                                                        
       8  import org.junit.jupiter.api.Test;
       9  import org.junit.jupiter.params.ParameterizedTest;
      10  import org.junit.jupiter.params.provider.CsvSource;
     ...
      78              .isThrownBy(() -> board.finishMatch("Mexico", " mex
          ico "))
      79              .withMessage("A team cannot play against itself");
      80      }
      81 +                                                               
      82 +    @ParameterizedTest                                         
      83 +    @CsvSource({                                               
      84 +        "Spain, Brazil",                                       
      85 +        "Mexico, Brazil",                                      
      86 +        "Brazil, Canada"                                       
      87 +    })                                                         
      88 +    void should_throw_match_not_found_when_finishing_unknown_ma
         +tch(String home, String away) {                                
      89 +        board.startMatch("Mexico", "Canada");                  
      90 +                                                               
      91 +        assertThatThrownBy(() -> board.finishMatch(home, away))
      92 +            .isInstanceOf(MatchNotFoundException.class)        
      93 +            .hasMessage("No match in progress with home team " 
         ++ home + " and away team " + away);                            
      94 +    }                                                          
      95  }

⏺ Bash(<scratchpad>/commit-guard.sh
      should_throw_match_not_found_when_finishing_unknown_match
      "test(finish-match): throw match not…)
  ⎿  verify OK (JaCoCo check included), 61 tests
     dc64a87 test(finish-match): throw match not found for an unknown match
      docs/QA-checklist.md                                     |  2 +-
     … +3 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      40    - [x] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`
      41    - [x] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      42    - [x] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`
      43 -  - [ ] `should_throw_match_not_found_when_finishing_unknown_ma
         -tch`                                                           
      43 +  - [x] `should_throw_match_not_found_when_finishing_unknown_ma
         +tch`                                                           
      44    - [ ] `should_allow_rematch_when_previous_match_finished`
      45  - [ ] **5. Ordering by total score**
      46    - [ ] `should_order_by_total_score_when_totals_differ`

⏺ Guard test 6 is committed and passes on the real code but fails in the scratch
  copy. Next I'm working on guard test 7, the rematch, where finishMatch
  doesn't remove the match in scratch. · summary

⏺ Bash(python3 -I - <<'EOF'
      import pathlib…)  ⎿  tests="1" errors="0" failures="0" (real tree)
     == mutated finishMatch in scratch copy ==
         public Match finishMatch(String home, String away) {
     … +11 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +12
       92              .isInstanceOf(MatchNotFoundException.class)
       93              .hasMessage("No match in progress with home team "
            + home + " and away team " + away);
       94      }
       95 +                                                              
       96 +    @Test                                                     
       97 +    void should_allow_rematch_when_previous_match_finished() {
       98 +        board.startMatch("Mexico", "Canada");                 
       99 +        board.updateScore("Mexico", "Canada", 0, 5);          
      100 +        board.finishMatch("Mexico", "Canada");                
      101 +                                                              
      102 +        Match rematch = board.startMatch("Mexico", "Canada"); 
      103 +                                                              
      104 +        assertThat(rematch).isEqualTo(new Match("Mexico", "Can
          +ada", 0, 0));                                                 
      105 +        assertThat(board.getSummary()).containsExactly(rematch
          +);                                                            
      106 +    }                                                         
      107  }

⏺ Bash(<scratchpad>/commit-guard.sh
      should_allow_rematch_when_previous_match_finished "test(finish-match):
      allow a rematch after t…)
  ⎿  verify OK (JaCoCo check included), 62 tests
     00a2447 test(finish-match): allow a rematch after the match is finishe
     d
     … +79 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      41    - [x] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      42    - [x] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`
      43    - [x] `should_throw_match_not_found_when_finishing_unknown_ma
          tch`
      44 -  - [ ] `should_allow_rematch_when_previous_match_finished`    
      44 +  - [x] `should_allow_rematch_when_previous_match_finished`    
      45  - [ ] **5. Ordering by total score**
      46    - [ ] `should_order_by_total_score_when_totals_differ`
      47  - [ ] **6. Tie-break**

⏺ Step 4 is finished on feat/finish-match. None of your stop conditions came up:
  test 1 was Red before its Green, and each guard test failed in its scratch
  copy. ./mvnw verify passed after every commit, with JaCoCo still at 100% lines
  and branches for InMemoryScoreBoard and Match. Nothing is pushed.

  The one assertion I changed was in test 1, which wasn't committed yet. As you
  asked, isEmpty() became containsExactly(other).

  #: –
  Test: plan: finishMatch in the API shape
  Real code: –
  Scratch copy, finishMatch broken so it…: –
  Result in scratch: –
  Commit: cefd673 docs(plan)
  ────────────────────────────────────────
  #: 1
  Test: should_remove_match_when_finished
  Real code: Red (doesn't compile), then Green
  Scratch copy, finishMatch broken so it…: –
  Result in scratch: –
  Commit: 80e2fca feat(finish-match), with README status, usage and tick
  ────────────────────────────────────────
  #: 2
  Test: …_when_name_has_different_case_or_padding (4 cases)
  Real code: pass
  Scratch copy, finishMatch broken so it…: compares the raw names
  Result in scratch: 4/4 fail (MatchNotFound)
  Commit: 1ac8f14 test
  ────────────────────────────────────────
  #: 3
  Test: …_finishing_with_null_team_name
  Real code: pass
  Scratch copy, finishMatch broken so it…: compares the raw names
  Result in scratch: fail (wrong exception type)
  Commit: a37d5e5 test
  ────────────────────────────────────────
  #: 4
  Test: …_finishing_with_blank_team_name (2 cases)
  Real code: pass
  Scratch copy, finishMatch broken so it…: compares the raw names
  Result in scratch: 2/2 fail
  Commit: f515de7 test
  ────────────────────────────────────────
  #: 5
  Test: …_finishing_with_same_team_on_both_sides
  Real code: pass
  Scratch copy, finishMatch broken so it…: compares the raw names
  Result in scratch: fail
  Commit: 730aeba test
  ────────────────────────────────────────
  #: 6
  Test: …_when_finishing_unknown_match (3 cases)
  Real code: pass
  Scratch copy, finishMatch broken so it…: does nothing when the match is
    unknown
  Result in scratch: 3/3 fail ("Expecting code to raise a throwable")
  Commit: dc64a87 test
  ────────────────────────────────────────
  #: 7
  Test: should_allow_rematch_when_previous_match_finished
  Real code: pass
  Scratch copy, finishMatch broken so it…: leaves the match on the board
  Result in scratch: fail (TeamAlreadyPlaying)
  Commit: 00a2447 test

  The suite now has 62 test runs: the 49 from before plus 13 in FinishMatchTest.
  Each guard commit also ticks its checklist line, and step 4 is fully ticked.

  Final InMemoryScoreBoard.java (only finishMatch is new):
  final class InMemoryScoreBoard implements ScoreBoard {

      private final List<Match> matches = new ArrayList<>();

      @Override
      public Match startMatch(String home, String away) {
          Match match = new Match(home, away, 0, 0);
          requireNotPlaying(match.home());
          requireNotPlaying(match.away());
          matches.add(match);
          return match;
      }

      private void requireNotPlaying(String team) {
          for (Match match : matches) {
              if (match.home().equals(team) || match.away().equals(team)) {
                  throw new TeamAlreadyPlayingException(team);
              }
          }
      }

      @Override
      public Match updateScore(String home, String away, int homeScore, int
  awayScore) {
          Match updated = new Match(home, away, homeScore, awayScore);
          matches.set(indexOf(updated), updated);
          return updated;
      }

      private int indexOf(Match wanted) {
          for (int i = 0; i < matches.size(); i++) {
              Match match = matches.get(i);
              if (match.home().equals(wanted.home()) &&
  match.away().equals(wanted.away())) {
                  return i;
              }
          }
          throw new MatchNotFoundException(wanted.home(), wanted.away());
      }

      @Override
      public Match finishMatch(String home, String away) {
          Match wanted = new Match(home, away, 0, 0);
          return matches.remove(indexOf(wanted));
      }

      @Override
      public List<Match> getSummary() {
          return List.copyOf(matches);
      }
  }

  Gaps (not in the plan, so none of these are added):
  - Swapped order: step 3 has a swapped-order test for updates (D10), but
    finishing Canada, Mexico isn't tested. Test 6's rows don't include it.
  - Error message names: there's no finish version of
    should_show_normalised_names_when_match_not_found. It's only covered
    indirectly, through the shared indexOf.
  - Board after a rejected finish: no test checks that the board is unchanged
    after a finish that throws.
  - Finishing twice: finishing the same match a second time isn't tested on its
    own.
  - New opponent after a finish: test 7 only restarts the same pair, not a team
    from the finished match against a new opponent.
  - D21 start number: "the rematch gets a new start number" is left to step 6
    (should_rank_rematch_as_latest_when_totals_equal).
  - AI.md: this session isn't logged in AI.md yet. Once it is, remember to run
    /export into docs/ai/.

  Refactor ideas:
  1. Lookup by names: in finishMatch, the new Match(home, away, 0, 0) exists
     only to validate and normalise the names, so the 0-0 is noise. indexOf
     could take the two names instead. That needs the normalising step pulled
     out of Match, either as a static helper or a small key record. It may be
     worth waiting for step 6, when the list holds Entry(match, startNumber) and
     indexOf changes anyway.
  2. Shared name-validation tests: the null, blank and same-team tests are now
     repeated three times, in StartMatchTest, UpdateScoreTest and
     FinishMatchTest. One parameterised test over the three operations would
     remove that, but it means rewriting tests that are already committed. So
     I'm only noting it.

  Do you want either refactor before I log the session in AI.md and you decide
  on the PR?

❯ No refactor now. Idea 1 waits for step 6, and skip idea 2.                    
                                                                                
  Add one guard test,                                                           
  should_throw_match_not_found_when_finishing_with_swapped_team_order (D10,     
  D13):                                                                         
  - start Mexico-Canada, finish "Canada, Mexico"                                
  - check the message, and that getSummary() still holds Mexico-Canada          
  - add its line to the plan and the checklist, prove in a scratch copy that it 
  can fail, wait before commiting it                                            
                                                                                
  Don't change existing tests. Skip the other gaps.                             

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git status -s && python3 -I - <<'EOF'
      import pathlib…)
  ⎿  diff --git a/docs/QA-checklist.md b/docs/QA-checklist.md
     index d3810fd..dc06e31 100644
     --- a/docs/QA-checklist.md
     … +42 lines (ctrl+o to expand)
  ⎿  Updated
     src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java +10
       94      }
       95 
       96      @Test
       97 +    void should_throw_match_not_found_when_finishing_with_swap
          +ped_team_order() {                                            
       98 +        Match started = board.startMatch("Mexico", "Canada"); 
       99 +                                                              
      100 +        assertThatThrownBy(() -> board.finishMatch("Canada", "
          +Mexico"))                                                     
      101 +            .isInstanceOf(MatchNotFoundException.class)       
      102 +            .hasMessage("No match in progress with home team C
          +anada and away team Mexico");                                 
      103 +        assertThat(board.getSummary()).containsExactly(started
          +);                                                            
      104 +    }                                                         
      105 +                                                              
      106 +    @Test                                                     
      107      void should_allow_rematch_when_previous_match_finished() {
      108          board.startMatch("Mexico", "Canada");
      109          board.updateScore("Mexico", "Canada", 0, 5);
  ⎿  Updated docs/plan.md +1
      178  - `should_throw_illegal_argument_when_finishing_with_blank_tea
           m_name` (D11)
      179  - `should_throw_illegal_argument_when_finishing_with_same_team
           _on_both_sides` (D11)
      180  - `should_throw_match_not_found_when_finishing_unknown_match`
           (D13)
      181 +- `should_throw_match_not_found_when_finishing_with_swapped_te
          +am_order` (D10, D13)                                          
      182  - `should_allow_rematch_when_previous_match_finished` (D21)
      183 
      184  **5. Ordering by total score**
  ⎿  Updated docs/QA-checklist.md +1
      41    - [x] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      42    - [x] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`
      43    - [x] `should_throw_match_not_found_when_finishing_unknown_ma
          tch`
      44 +  - [x] `should_throw_match_not_found_when_finishing_with_swapp
         +ed_team_order`                                                 
      45    - [x] `should_allow_rematch_when_previous_match_finished`
      46  - [ ] **5. Ordering by total score**
      47    - [ ] `should_order_by_total_score_when_totals_differ`

⏺ The test and its plan and checklist lines are in. Next, the scratch copy,
  where finishMatch will find the match in either team order:

  Called ccd_turn 2 times, ran 2 shell commands (ctrl+o to expand)

⏺ I've added the swapped-order guard test and proved it can fail. Nothing is
  committed yet, and no existing test changed.

  Test (FinishMatchTest.java:96
  (src/test/java/com/simplelibrary/scoreboard/FinishMatchTest.java:96)), placed
  right after the unknown-match test:
  @Test
  void should_throw_match_not_found_when_finishing_with_swapped_team_order() {
      Match started = board.startMatch("Mexico", "Canada");

      assertThatThrownBy(() -> board.finishMatch("Canada", "Mexico"))
          .isInstanceOf(MatchNotFoundException.class)
          .hasMessage("No match in progress with home team Canada and away team 
  Mexico");
      assertThat(board.getSummary()).containsExactly(started);
  }

  - Plan and checklist: each has a new line after …_finishing_unknown_match. The
    plan line reads
    should_throw_match_not_found_when_finishing_with_swapped_team_order (D10,
    D13). The checklist line is ticked, like the other guard tests.
  - Real code: the test passes.
  - Scratch copy: I changed finishMatch so it finds the match in either team
    order. There the test fails with "Expecting code to raise a throwable",
    because the swapped finish removes Mexico-Canada instead of throwing.
  - ./mvnw verify: passes with 63 test runs, and JaCoCo still reports 100% lines
    and branches for InMemoryScoreBoard and Match.

  Changed but not committed: FinishMatchTest.java, docs/plan.md and
  docs/QA-checklist.md. I'd use the same subject as the step 3 version:
  test(finish-match): guard against a swapped team order.

  Shall I commit these three files with that message?

❯ I committed the swapped-order guard test myself. No refactor in this step:    
  lookup by names waits for step 6, and the shared validation tests are         
  skipped.                                                                      
                                                                                
  Now close step 4:                                                             
  1. Check README.md against the code and propose any fixes.                    
  2. Draft the AI.md "Prompt history" entry and "Corrections" rows, as short as 
  the others. The prompts were drafted with Claude (chat) and approved by me.   
  Show me the drafts and wait for my OK.                                        
  3. Remind me to run /export to docs/ai/session-09-finish-match.md. Then check 
  it for local paths, emails and secrets, and mask local paths as before.       

  Called ccd_turn 2 times, ran 4 shell commands (ctrl+o to expand)

⏺ I checked the README against the code and drafted the AI.md entries below. I
  haven't changed any files.

  1. README check

  Almost everything in the README matches the code. The usage example is right:
  finishMatch returns the final score, so it prints Mexico 0 – Canada 5. The D11
  rule on null, blank and same-team names now covers all three operations, and
  D13 covers the unknown match.

  I suggest two fixes:

  Where: Status line
  Now: "Not built yet: sorting and thread safety"
  Proposed: "Not built yet: sorting with start numbers, and thread safety"
  Why: D21 ("the new one gets a new start number") and the D4 trade-off
    describe start numbers, which don't exist yet.
  ────────────────────────────────────────
  Where: Usage, after finishMatch (optional)
  Now: –
  Proposed: board.getSummary(); // now empty; the earlier summary still holds
    the match
  Why: It shows that the match leaves the board, and the D5 snapshot.

  These would be a separate docs(readme): commit, as you did in 19588e3.

  2. AI.md drafts

  Prompt history (after entry 8):

  #### 9. Finish a match ([export](docs/ai/session-09-finish-match.md))

  - **Goal:** step 4: finish a match and return its final score.
  - **Key prompt:** "It removes the match and returns its last snapshot, with
  the final score, not 0-0."
  - **Result:** `finishMatch` and 8 tests, plus `ScoreBoardTest` split into one
  test class per operation.
  - **My changes:** approved the API and return value up front, in prompts
  drafted with Claude (chat) and approved by me, asked for the split and a
  second match in the first test, added one guard test for a swapped team order,
  committed the split and that test myself, and postponed or skipped both
  refactors.

  If you'd rather show the split, an alternative key prompt is "Only move tests.
  Don't change names, bodies or assertions."

  Corrections (rows to add):

  | A finish test with one match, ending in an empty summary | A second match
  that must stay on the board |
  | Looking up a match by its names right after `finishMatch` | Waits for step
  6, when the board stores entries with start numbers |
  | One shared test for the name checks of all three operations | Skipped; the
  tests stay per operation |

  For the same commit, I'd also tick the step 4 heading in docs/QA-checklist.md,
  as 741e3e0 did for step 3. The commit would be docs(ai): log the finish match
  session, with AI.md, the export and the checklist tick.

  3. Export

  Please run this in the session's message box:
  /export docs/ai/session-09-finish-match.md
  Afterwards I'll check the file for local paths, emails and secrets. I'll mask
  local paths as in export 8: the home folder becomes ~ and the scratchpad paths
  become <scratchpad>.

  Are the README fixes and the AI.md drafts OK to apply as shown?

❯ Apply these changes, without committing yet:                                  
  - README: only the status line fix. Skip the optional usage line.             
  - AI.md Prompt history: use your entry, but make "My changes": "approved the  
  API and return value up front, in prompts drafted with Claude (chat); asked   
  for the test split and a second match in the first test; added a guard test   
  for a swapped team order; committed the split and that test myself."          
  - AI.md Corrections: add only the first row (the second match). Drop the      
  other two: you proposed waiting and only noted the shared tests, so I did not 
  override you.                                                                 
  - Tick the step 4 heading.                                                    
    Then wait for my export                                                     

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git status -s && python3 -I - <<'EOF'
      import pathlib…)
  ⎿  diff --git a/AI.md b/AI.md
     index 0e8428e..aedba03 100644
     --- a/AI.md
     … +49 lines (ctrl+o to expand)
  ⎿  Updated README.md +1 -1
      3  A small Java library that keeps the scores of football matches w
         hile they are being played.
      4  You can start a match, update its score, finish it, and get a so
         rted summary of the matches in progress.
      5 
      6 -> **Status:** in progress. You can start a match, update its sco
        -re, finish it and get the summary. Not built yet: sorting and th
        -read safety; this page already describes them. Progress: [QA che
        -cklist](docs/QA-checklist.md).                                  
      6 +> **Status:** in progress. You can start a match, update its sco
        +re, finish it and get the summary. Not built yet: sorting with s
        +tart numbers, and thread safety; this page already describes the
        +m. Progress: [QA checklist](docs/QA-checklist.md).              
      7 
      8  ## Build and test
      9 
  ⎿  Updated AI.md +8
      68  - **Result:** `updateScore`, `MatchNotFoundException` and 12 te
          sts, plus a D2 exception for guard tests in the [plan](docs/pla
          n.md).
      69  - **My changes:** approved the API, error messages and test ord
          er up front, in a prompt drafted with a second Claude (chat), a
          ccepted two extra tests for gaps the agent found, and chose one
           of five refactors.
      70 
      71 +#### 9. Finish a match ([export](docs/ai/session-09-finish-matc
         +h.md))                                                         
      72 +                                                               
      73 +- **Goal:** step 4: finish a match and return its final score. 
      74 +- **Key prompt:** "It removes the match and returns its last sn
         +apshot, with the final score, not 0-0."                        
      75 +- **Result:** `finishMatch` and 8 tests, plus `ScoreBoardTest` 
         +split into one test class per operation.                       
      76 +- **My changes:** approved the API and return value up front, i
         +n prompts drafted with Claude (chat); asked for the test split 
         +and a second match in the first test; added a guard test for a 
         +swapped team order; committed the split and that test myself.  
      77 +                                                               
      78  #### Without an export
      79 
      80  - **README and AI.md:** one page each, with TODO instead of gue
          sses. I approved the outline first, wrote the reasons for D11,
          D14 and D16, and replaced synchronised methods with one private
           lock (D14).
     ...
      109  | Case-sensitive names, so "Spain" and "spain" are two teams |
            One normalised form, always stored and shown as "Spain" (D11)
            |
      110  | An already-playing test that checked only the exception type
           , with padding only on the home side | It also checks which te
           am the exception names, and padding on the away side |
      111  | Moving the exceptions back to the main package | Kept them i
           n the `exceptions` subpackage (D22) |
      112 +| A finish test with one match, ending in an empty summary | A
          + second match that must stay on the board |                   
  ⎿  Updated docs/QA-checklist.md +1 -1
      34    - [x] `should_throw_match_not_found_when_team_order_is_swappe
          d`
      35    - [x] `should_update_only_that_match_when_it_was_not_started_
          first`
      36    - [x] `should_show_normalised_names_when_match_not_found`
      37 -- [ ] **4. Finish a match**                                    
      37 +- [x] **4. Finish a match**                                    
      38    - [x] `should_remove_match_when_finished`
      39    - [x] `should_finish_match_when_name_has_different_case_or_pa
          dding`
      40    - [x] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`

  Called ccd_turn (ctrl+o to expand)

⏺ I've applied all four changes as you asked, and nothing is committed:

  - README.md: the status line now says "Not built yet: sorting with start
    numbers, and thread safety". I left out the optional usage line.
  - AI.md prompt history: entry 9 is added, with your wording for "My changes".
    "8 tests" is the number of methods in FinishMatchTest, including the
    swapped-order one.
  - AI.md corrections: only the second-match row is added.
  - docs/QA-checklist.md: the step 4 heading is ticked.

  Once you've exported, tell me. I'll check docs/ai/session-09-finish-match.md
  for local paths, emails and secrets, and mask the paths as in export 8.

  Please run this in the message box:
  /export docs/ai/session-09-finish-match.md