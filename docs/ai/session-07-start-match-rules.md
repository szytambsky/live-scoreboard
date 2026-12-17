 ▐▛███▛█   Claude Code v2.1.352
▝▜██████▀  Opus 5.5 · Claude Pro
 ▝▝   ▝▝   ~/IdeaProjects/live-scoreboard


❯ I've created new branch for step 2 which are remaining 9 tests                
  First read "CLAUDE.md", "docs/plan.md" and "docs/QA-checklist.md".            
                                                                                
  The shared commit for the first two tests was a one-time exception. Here, one 
  test = one Green = one commit. If there's another reason to split it up, let  
  me know                                                                       
                                                                                
  I've prepared the test fialing with:                                          
  Expected :Match[home=Mexico, away=Canada, homeScore=0, awayScore=0]           
  Actual   :Match[home=  Mexico, away=Canada  , homeScore=0, awayScore=0]       
  @Test                                                                         
  void should_strip_whitespace_when_team_name_is_padded() {                     
      Match started = board.startMatch("  Mexico", "Canada  ");                 
                                                                                
      assertThat(started).isEqualTo(new Match("Mexico", "Canada", 0, 0));       
  }                                                                             
  Propose me a place where we could strip the names                             

  Searched for 1 pattern, read 1 file, called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ I'd strip the names in a compact constructor in Match.java
  (src/main/java/com/simplelibrary/scoreboard/Match.java:3). The plan (D11) says
  names are stripped but not where, so this is your call. I haven't changed
  anything.

  public record Match(String home, String away, int homeScore, int awayScore) {

      public Match {
          home = home.strip();
          away = away.strip();
      }
  }

  For
  A. Match constructor (my pick): No Match can hold a padded name, even one
    built by a caller, since the record is public. The D11 null, blank and
    same-team checks fit here too.
  B. InMemoryScoreBoard.startMatch: Smallest change; Match stays plain data.
  C. Package-private type, e.g. Teams(home, away): One place for stripping,
    validation and the ordered-pair key (D10).
  ────────────────────────────────────────
  Against
  A. Match constructor (my pick): Update and finish still need clean names to
    look up a match.
  B. InMemoryScoreBoard.startMatch: new Match(" Spain", …) stays padded, and
    update and finish must repeat the stripping.
  C. Package-private type, e.g. Teams(home, away): Too much for one test, and
    a new type that isn't in the plan.

  With A, the lookup problem first shows up in step 3. If it causes duplication,
  we can extract a helper or C in a Refactor commit.

  The next two tests should still start Red with A: a null name throws
  NullPointerException instead of IllegalArgumentException, and a blank name
  becomes "" and is accepted.

  Two later tests in this step need care with "one test = one Green":
  1. should_treat_teams_as_different_when_name_case_differs will pass right
     away, because equals is already case-sensitive. Moving it earlier doesn't
     help, as nothing rejects those names before the D9 check exists. You could
     commit it as a separate test: commit, or put it in the same commit as the
     D9 test.
  2. should_keep_returned_summary_unchanged_when_board_changes_later will pass
     right away if the test before it is made green with List.copyOf. Using
     Collections.unmodifiableList there first keeps this one Red, and
     List.copyOf then turns it Green.

  The README already describes the stripping, so this commit only needs the
  test, the code and the QA checklist tick.

  Should I strip the names in the Match constructor (option A)?

❯ Yes, option A. I already added the compact constructor to Match.java myself,  
  so don't rewrite it.                                                          
  Run ./mvnw verify, tick the test in docs/QA-checklist.md                      
                                                                                
  Rule: Match is responsible for ensuring the names are correct, while the      
  array (InMemoryScoreBoard) tracks the status of the matches.                  
                                                                                
  Each operation works the same way:                                            
  Create a Match using the provided names. Incorrect names are filtered out at  
  this stage.                                                                   
  Search or compare using match.home() and match.away(), never using raw        
  parameters.                                                                   
  Add, update, or delete a match.                                               
                                                                                
  So, you should finish the commit with the constructor and move on to the null 
  check. Don't change your plan until you get to the case sensitivity check     
  (an exception to D2) and before step 3.                                       

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(sed -i '' 's/- \[ \] `should_strip_whitespace_when_team_name_is_padded`/-
      [x] `should_strip_whitespace_when_team_name_is_padded`/'
      docs/QA-checklist.md && git d…)
  ⎿  diff --git a/docs/QA-checklist.md b/docs/QA-checklist.md
     index ce9bb98..99a04b3 100644
     --- a/docs/QA-checklist.md
     … +38 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
       9    - [x] `should_return_empty_summary_when_no_match_started`
      10  - [ ] **2. Start a match**
      11    - [x] `should_list_match_at_0_0_when_match_started`
      12 -  - [ ] `should_strip_whitespace_when_team_name_is_padded`     
      12 +  - [x] `should_strip_whitespace_when_team_name_is_padded`     
      13    - [ ] `should_throw_illegal_argument_when_starting_with_null_
          team_name`
      14    - [ ] `should_throw_illegal_argument_when_starting_with_blank
          _team_name`
      15    - [ ] `should_throw_illegal_argument_when_starting_with_same_
          team_on_both_sides`

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index 7c05897..c79b7e2 100644
     … +49 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +7
      1  package com.simplelibrary.scoreboard;
      2 
      3  import static org.assertj.core.api.Assertions.assertThat;
      4 +import static org.assertj.core.api.Assertions.assertThatIllegalA
        +rgumentException;                                               
      5 
      6  import org.junit.jupiter.api.Test;
      7 
     ...
      28 
      29          assertThat(started).isEqualTo(new Match("Mexico", "Cana
          da", 0, 0));
      30      }
      31 +                                                               
      32 +    @Test                                                      
      33 +    void should_throw_illegal_argument_when_starting_with_null_
         +team_name() {                                                  
      34 +        assertThatIllegalArgumentException().isThrownBy(() -> b
         +oard.startMatch(null, "Canada"));                              
      35 +        assertThatIllegalArgumentException().isThrownBy(() -> b
         +oard.startMatch("Mexico", null));                              
      36 +    }                                                          
      37  }

⏺ Your constructor is committed as d8759ee, and the null-name test is now Red
  for the expected reason. ./mvnw verify passed before the commit, which holds
  the constructor, the strip test and the checklist tick. Nothing is pushed.

  Red, not committed (ScoreBoardTest.java:33
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:33)):

  @Test
  void should_throw_illegal_argument_when_starting_with_null_team_name() {
      assertThatIllegalArgumentException().isThrownBy(() ->
  board.startMatch(null, "Canada"));
      assertThatIllegalArgumentException().isThrownBy(() ->
  board.startMatch("Mexico", null));
  }

  Expecting actual throwable to be an instance of:
    java.lang.IllegalArgumentException
  but was:
    java.lang.NullPointerException: Cannot invoke "String.strip()" because 
  "home" is null

  Both sides are checked, so guarding only home would not pass.

  Proposed minimal Green, in Match as your rule says:

  public Match {
      if (home == null || away == null) {
          throw new IllegalArgumentException("Team names must not be null");
      }
      home = home.strip();
      away = away.strip();
  }

  I'll follow your rule for every operation: build the Match, compare with
  match.home() and match.away(), then change the list. I'll leave docs/plan.md
  alone and stop to ask you at the case-sensitivity test and again before step
  3. The step 3 stop matters because the invalid-name tests for update and
  finish will probably pass right away once Match does the validation.

  Should I add this null check to Match, run ./mvnw verify, tick the checklist
  and commit it?

❯ Ok I see the test                                                             
  should_throw_illegal_argument_when_starting_with_null_team_name               
  it fails with java.lang.NullPointerException: Cannot invoke "String.strip()"  
  because "home" is null.                                                       
  I've added simple check in Match record:                                      
                                                                                
  public Match {                                                                
          if (home == null || away == null) {                                   
              throw new IllegalArgumentException("Team names must not be        
  null");                                                                       
          }                                                                     
  ...                                                                           
                                                                                
  Now it passes  tests and Jacoco threshold is met.                             
                                                                                
  Commit the test and the Match code and the tick together. Don't push.         
                                                                                
  Then write the next test,                                                     
  should_throw_illegal_argument_when_starting_with_blank_team_name. Cover both  
  sides and use a whitespace-only name as well as an empty one. Show me the Red 
  result and the proposed minimal Green, and wait for my OK.                    

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(sed -i '' 's/- \[ \]
      `should_throw_illegal_argument_when_starting_with_null_team_name`/- [x]
      `should_throw_illegal_argument_when_starting_with_null_team_name`/'…)
  ⎿  diff --git a/docs/QA-checklist.md b/docs/QA-checklist.md
     index 99a04b3..0094be5 100644
     --- a/docs/QA-checklist.md
     … +20 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      10  - [ ] **2. Start a match**
      11    - [x] `should_list_match_at_0_0_when_match_started`
      12    - [x] `should_strip_whitespace_when_team_name_is_padded`
      13 -  - [ ] `should_throw_illegal_argument_when_starting_with_null_
         -team_name`                                                     
      13 +  - [x] `should_throw_illegal_argument_when_starting_with_null_
         +team_name`                                                     
      14    - [ ] `should_throw_illegal_argument_when_starting_with_blank
          _team_name`
      15    - [ ] `should_throw_illegal_argument_when_starting_with_same_
          team_on_both_sides`
      16    - [ ] `should_throw_team_already_playing_when_either_team_is_
          in_progress`

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index c79b7e2..2361b08 100644
     … +51 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +9
       4  import static org.assertj.core.api.Assertions.assertThatIllegal
          ArgumentException;
       5 
       6  import org.junit.jupiter.api.Test;
       7 +import org.junit.jupiter.params.ParameterizedTest;             
       8 +import org.junit.jupiter.params.provider.ValueSource;          
       9 
      10  class ScoreBoardTest {
      11 
     ...
      36          assertThatIllegalArgumentException().isThrownBy(() -> b
          oard.startMatch(null, "Canada"));
      37          assertThatIllegalArgumentException().isThrownBy(() -> b
          oard.startMatch("Mexico", null));
      38      }
      39 +                                                               
      40 +    @ParameterizedTest                                         
      41 +    @ValueSource(strings = {"", "   "})                        
      42 +    void should_throw_illegal_argument_when_starting_with_blank
         +_team_name(String blank) {                                     
      43 +        assertThatIllegalArgumentException().isThrownBy(() -> b
         +oard.startMatch(blank, "Canada"));                             
      44 +        assertThatIllegalArgumentException().isThrownBy(() -> b
         +oard.startMatch("Mexico", blank));                             
      45 +    }                                                          
      46  }

⏺ The null-name Green is committed as a5b6a79 (test, Match and checklist tick
  together), after ./mvnw verify passed. Nothing is pushed. The blank-name test
  is now Red.

  Red, not committed (ScoreBoardTest.java:42
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:42)):

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void should_throw_illegal_argument_when_starting_with_blank_team_name(String
  blank) {
      assertThatIllegalArgumentException().isThrownBy(() ->
  board.startMatch(blank, "Canada"));
      assertThatIllegalArgumentException().isThrownBy(() ->
  board.startMatch("Mexico", blank));
  }

  blank_team_name(String)[1]  ""     Expecting code to raise a throwable.
  blank_team_name(String)[2]  "   "  Expecting code to raise a throwable.

  Both cases fail because the board accepts a blank name and starts the match. I
  made the test parameterized so the empty and whitespace-only names are
  reported separately. It needs no new dependency.

  Proposed minimal Green, in Match between the null check and the stripping:

  public Match {
      if (home == null || away == null) {
          throw new IllegalArgumentException("Team names must not be null");
      }
      if (home.isBlank() || away.isBlank()) {
          throw new IllegalArgumentException("Team names must not be blank");
      }
      home = home.strip();
      away = away.strip();
  }

  isBlank() and strip() use the same definition of whitespace, so no name can
  pass the check and then become empty. I kept the two checks separate so the
  message says what was wrong.

  Should I add this blank check to Match, run ./mvnw verify, tick the checklist
  and commit it?

❯ The test should_throw_illegal_argument_when_starting_with_blank_team_name     
  passed now. I've added minimal Green check in Match record. I also checked    
  the point in QA-checklist regarding the mentioned test.                       
  Personally comitted the GREEN case. Go ahead to next test, create it for me.  

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(git log -3 --format='%h | %s | %b'; git diff --stat a5b6a79 c78b628;
      python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  113fbd9 | feat(match-start): reject blank team name |
     c78b628 | feat(match-start): reject null team names |
     d8759ee | feat(match-start): strip whitespace from team names | Co-Aut
     … +33 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +6
      43          assertThatIllegalArgumentException().isThrownBy(() -> b
          oard.startMatch(blank, "Canada"));
      44          assertThatIllegalArgumentException().isThrownBy(() -> b
          oard.startMatch("Mexico", blank));
      45      }
      46 +                                                               
      47 +    @Test                                                      
      48 +    void should_throw_illegal_argument_when_starting_with_same_
         +team_on_both_sides() {                                         
      49 +        assertThatIllegalArgumentException().isThrownBy(() -> b
         +oard.startMatch("Mexico", "Mexico"));                          
      50 +        assertThatIllegalArgumentException().isThrownBy(() -> b
         +oard.startMatch("Mexico", " Mexico "));                        
      51 +    }                                                          
      52  }

⏺ The same-team test is written and Red. Your blank-name commit 113fbd9 is in
  place, and ./mvnw verify passed on it before I added the new test.

  Red, not committed (ScoreBoardTest.java:48
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:48)):

  @Test
  void
  should_throw_illegal_argument_when_starting_with_same_team_on_both_sides() {
      assertThatIllegalArgumentException().isThrownBy(() ->
  board.startMatch("Mexico", "Mexico"));
      assertThatIllegalArgumentException().isThrownBy(() ->
  board.startMatch("Mexico", " Mexico "));
  }

  same_team_on_both_sides:49  Expecting code to raise a throwable.

  It fails because the board accepts Mexico against Mexico. The run stops at the
  first assertion, so the padded one hasn't been reached yet. I included it so
  the check has to compare stripped names (D11).

  Proposed minimal Green, at the end of the Match constructor, after the
  stripping:

      home = home.strip();
      away = away.strip();
      if (home.equals(away)) {
          throw new IllegalArgumentException("A team cannot play against 
  itself");
      }
  }

  If the check came before strip(), "Mexico" against " Mexico " would get
  through.

  Commit trailer: the null-name commit is now c78b628, with the same content as
  my a5b6a79 but without the Co-Authored-By: Claude line. I take that as your
  preference and will leave the line out of future commits unless you tell me
  otherwise. d8759ee still has it.

  Should I add this same-team check to Match, run ./mvnw verify, tick the
  checklist and commit it?

❯ It fails as it suppose to:                                                    
                                                                                
  [ERROR]   ScoreBoardTest.should_throw_illegal_argument_when_starting_with_sam 
  e_team_on_both_sides:49                                                       
  Expecting code to raise a throwable.                                          
                                                                                
                                                                                
  [INFO]                                                                        
  [ERROR] Tests run: 8, Failures: 1, Errors: 0, Skipped: 0                      
                                                                                
  I've added the check that team cannot play against itself now the test suit   
  passes.                                                                       
  Its green I again committed  and I checked off that item on the checklist.    
  Go to the next test to check its RED GREEN behaviour.                         

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index 15c6ecc..2cc32cc 100644
     … +129 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +17
       2 
       3  import static org.assertj.core.api.Assertions.assertThat;
       4  import static org.assertj.core.api.Assertions.assertThatIllegal
          ArgumentException;
       5 +import static org.assertj.core.api.Assertions.assertThatThrownB
         +y;                                                             
       6 
       7  import org.junit.jupiter.api.Test;
       8  import org.junit.jupiter.params.ParameterizedTest;
       9 +import org.junit.jupiter.params.provider.CsvSource;            
      10  import org.junit.jupiter.params.provider.ValueSource;
      11 
      12  class ScoreBoardTest {
     ...
      51          assertThatIllegalArgumentException().isThrownBy(() -> b
          oard.startMatch("Mexico", "Mexico"));
      52          assertThatIllegalArgumentException().isThrownBy(() -> b
          oard.startMatch("Mexico", " Mexico "));
      53      }
      54 +                                                               
      55 +    @ParameterizedTest                                         
      56 +    @CsvSource({                                               
      57 +            "Mexico, Brazil",                                  
      58 +            "Brazil, Mexico",                                  
      59 +            "Canada, Brazil",                                  
      60 +            "Brazil, Canada",                                  
      61 +            "' Mexico ', Brazil"                               
      62 +    })                                                         
      63 +    void should_throw_team_already_playing_when_either_team_is_
         +in_progress(String home, String away) {                        
      64 +        board.startMatch("Mexico", "Canada");                  
      65 +                                                               
      66 +        assertThatThrownBy(() -> board.startMatch(home, away)) 
      67 +                .isInstanceOf(TeamAlreadyPlayingException.class
         +);                                                             
      68 +    }                                                          
      69  }

⏺ The team-already-playing test (D9) is written and Red. Your same-team commit
  0235a45 is in place, and ./mvnw verify passed on it first.

  Red, not committed (ScoreBoardTest.java:63
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:63)):

  @ParameterizedTest
  @CsvSource({
          "Mexico, Brazil",
          "Brazil, Mexico",
          "Canada, Brazil",
          "Brazil, Canada",
          "' Mexico ', Brazil"
  })
  void should_throw_team_already_playing_when_either_team_is_in_progress(String
  home, String away) {
      board.startMatch("Mexico", "Canada");

      assertThatThrownBy(() -> board.startMatch(home, away))
              .isInstanceOf(TeamAlreadyPlayingException.class);
  }

  The first four rows put each playing team on each side. The padded row fails
  if the board ever compares raw parameters instead of match.home().

  In your project this is a compilation error, because
  TeamAlreadyPlayingException doesn't exist yet. In a scratch copy with only the
  exception added, all five rows fail with Expecting code to raise a throwable,
  so the rule itself is missing too.

  Proposed minimal Green

  New file TeamAlreadyPlayingException.java, public as in D22:

  package com.simplelibrary.scoreboard;

  public class TeamAlreadyPlayingException extends IllegalStateException {

      public TeamAlreadyPlayingException(String team) {
          super(team + " is already playing");
      }
  }

  In InMemoryScoreBoard.java
  (src/main/java/com/simplelibrary/scoreboard/InMemoryScoreBoard.java:11):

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

  In the scratch copy, ./mvnw verify passes with this Green, and every line and
  branch is covered. Both checks run before matches.add, so a rejected start
  leaves the board unchanged.

  The test after this one is the case-sensitivity test, where I'll stop for your
  decision on the D2 exception.

  Should I add this exception and check to the project, run ./mvnw verify, tick
  the checklist and commit it?

❯ Each parametrized test is failing now                                         
  ERROR] Tests run: 13, Failures: 5, Errors: 0, Skipped: 0                      
  and we are at stage of RED phase.                                             
  I've created the exception.                                                   
                                                                                
  However, the test only checks the exception type. If someone accidentally     
  passed the second team, it would still pass. Added a column with the playing  
  team and check the message.                                                   
  I’ve also added the last row. Until now, spaces were only checked on the home 
  side, so using away without any formatting would have been unnoticed.         
                                                                                
  Already commited. We can go ahead with next test, please create it for me.    

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index 854c022..a384191 100644
     … +58 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +8
      70                  .isInstanceOf(TeamAlreadyPlayingException.class
          )
      71              .hasMessage(playingTeam + " is already playing");
      72      }
      73 +                                                               
      74 +    @Test                                                      
      75 +    void should_treat_teams_as_different_when_name_case_differs
         +() {                                                           
      76 +        Match first = board.startMatch("Spain", "spain");      
      77 +        Match second = board.startMatch("SPAIN", "Brazil");    
      78 +                                                               
      79 +        assertThat(board.getSummary()).containsExactlyInAnyOrde
         +r(first, second);                                              
      80 +    }                                                          
      81  }
⏺ The case-sensitivity test passes right away, so I've stopped. It has no Red
  because String.equals already treats "Spain" and "spain" as different. Your
  commit dcb7d03 passed ./mvnw verify before I added it, and your playing-team
  column and padded away row close two real gaps in my test.

  New test, not committed (ScoreBoardTest.java:75
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:75)):

  @Test
  void should_treat_teams_as_different_when_name_case_differs() {
      Match first = board.startMatch("Spain", "spain");
      Match second = board.startMatch("SPAIN", "Brazil");

      assertThat(board.getSummary()).containsExactlyInAnyOrder(first, second);
  }

  To prove it can fail, I switched each of the three name comparisons to
  equalsIgnoreCase in scratch copies. This was the only test that failed each
  time:

  ┌───────────────────────────────────────┬─────────────────────────────────┐
  │          Comparison changed           │             Result              │
  ├───────────────────────────────────────┼─────────────────────────────────┤
  │ home.equals(away) in Match            │ A team cannot play against      │
  │                                       │ itself                          │
  ├───────────────────────────────────────┼─────────────────────────────────┤
  │ match.home().equals(team) in the      │ SPAIN is already playing        │
  │ board                                 │                                 │
  ├───────────────────────────────────────┼─────────────────────────────────┤
  │ match.away().equals(team) in the      │ SPAIN is already playing        │
  │ board                                 │                                 │
  └───────────────────────────────────────┴─────────────────────────────────┘

  So it's worth keeping as a guard for D11. I suggest its own test(match-start):
  … commit, with this added to D2 in docs/plan.md:

  ▎ Second exception: should_treat_teams_as_different_when_name_case_differs has
  ▎ no Red, because equals is already case-sensitive. It guards D11 and is 
  ▎ committed on its own as test:.

  Your commit also conflicts with the plan: TeamAlreadyPlayingException is in
  com.simplelibrary.scoreboard.exceptions, but D22 puts the public API in
  com.simplelibrary.scoreboard. I'd move it back, so callers import everything
  from one package. If you prefer the subpackage, D22 needs updating. Either
  way, it's best settled before step 3 adds MatchNotFoundException.

  I'll log your changes to the already-playing test under "Corrections" in AI.md
  with the end-of-session entry.

  Should I add that exception to D2 and commit it with the test and the
  checklist tick as one test: commit?

❯ D11 changes: "spain", "SPAIN" and "Spain" are the same team, always stored    
  and shown as "Spain".                                                         
  Drop the uncommitted case-sensitivity test. No D2 exception.                  
                                                                                
  RULES                                                                         
  - Normalise in the Match constructor, not in toString().                      
  - Strip, then capitalise each word (split on space or hyphen), rest lower     
  case, Locale.ROOT.                                                            
  - "USA" becomes "Usa". Accepted cost: document it, no special cases.          
  - Exceptions stay in the .exceptions package. Update D22.                     
                                                                                
  FIRST                                                                         
  Propose the docs(plan) change (D11, D22, API shape, tests, QA checklist).     
  Wait for my OK.                                                               
                                                                                
  STEP 2 TESTS, in this order                                                   
  1. should_throw_team_already_playing_when_name_case_differs                   
     Green: equalsIgnoreCase in the board                                       
  2. should_throw_illegal_argument_when_team_names_differ_only_in_case          
     Green: equalsIgnoreCase in Match                                           
  3. should_capitalise_team_names_when_match_started                            
     Both sides: "spain", "SPAIN", "south korea", "guinea-bissau"               
     Compare home() and away() with plain strings                               
     Green: normalise in the constructor                                        
     Then a Refactor commit: back to equals                                     
  4. should_format_match_like_brief_when_converted_to_string                    
     "uruguay", "ITALY" -> "Uruguay 6 – Italy 6"                                
                                                                                
  ADD TO THE PLAN FOR LATER                                                     
  - Step 3: should_update_match_when_name_has_different_case_or_padding         
  - Step 4: should_finish_match_when_name_has_different_case_or_padding         
                                                                                
  EACH TEST                                                                     
  Show me Red and the minimal Green, then wait for my OK. Passes right away?    
  Stop.                                                                         
                                                                                
  DOCS                                                                          
  README (D11, D22) in the same commit as the change. D11 under "Corrections"   
  in AI.md at the end. Don't push.                                              

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(git restore
      src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java && git
      status -sb
      S=<scratchpad>/docs-draft; rm…)
  ⎿  ## feat/start-match-rules
     diff -ru a/README.md b/README.md
     --- a/README.md 2026-12-17 17:19:49
     … +163 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     -8
  ⎿  (a git step in this command can move the working tree, so these may be
     its changes, not edits) (ctrl+o to expand)

⏺ The case-sensitivity test is dropped, and the working tree is clean. Below is
  the proposed docs change. I drafted it in a scratch copy, so no docs have been
  edited yet.

  docs/plan.md, D11 (the sentences on null, blank, same-team and custom
  exceptions stay as they are):

  ▎ Team names are normalised in the Match constructor, not in toString(): 
  ▎ leading and trailing whitespace is stripped, then each word (split on a 
  ▎ space or a hyphen) is capitalised and the rest is lower case, using 
  ▎ Locale.ROOT. "spain", "SPAIN" and " Spain " are the same team, always stored
  ▎ and shown as "Spain". Rationale: one team cannot enter the board twice 
  ▎ because of case or padding, and names always look the same. Cost: "USA" 
  ▎ becomes "Usa"; there are no special cases. This will be noted in "Trade-offs
  ▎ made" in README.md. Alternative: case-sensitive names, where "Spain" and 
  ▎ "spain" are different teams.

  docs/plan.md, D22

  ▎ Package com.simplelibrary.scoreboard, with the exceptions in 
  ▎ com.simplelibrary.scoreboard.exceptions. (rest unchanged)

  docs/plan.md, API shape

  -public record Match(String home, String away, int homeScore, int awayScore) {
  /* ... */ }
  +public record Match(String home, String away, int homeScore, int awayScore) {
  +    public Match { /* validates and normalises the names (D11) */ }
  +    /* ... */
  +}
   ...
  +
  +// package com.simplelibrary.scoreboard.exceptions
   public class MatchNotFoundException extends IllegalStateException { /* ... */
  }

  Tests, in both the plan and the QA checklist

   Step 2, after
  should_throw_team_already_playing_when_either_team_is_in_progress
  -should_treat_teams_as_different_when_name_case_differs
  +should_throw_team_already_playing_when_name_case_differs
  +should_throw_illegal_argument_when_team_names_differ_only_in_case
  +should_capitalise_team_names_when_match_started

   Step 3, after should_show_new_score_when_score_updated
  +should_update_match_when_name_has_different_case_or_padding

   Step 4, after should_remove_match_when_finished
  +should_finish_match_when_name_has_different_case_or_padding

  README.md, in the same commit

  -| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundException`, 
  `TeamAlreadyPlayingException` | See D16 | – |
  +| D22 | Public API: `ScoreBoard`, `Match`, and in the `exceptions` subpackage
  `MatchNotFoundException`, `TeamAlreadyPlayingException` | See D16 | – |

  -- **Names are stripped but case-sensitive (D11).** `" Spain"` and `"Spain"` 
  cannot become two teams by accident, and the keys stay simple.
  +- **Names are normalised (D11).** `"spain"`, `"SPAIN"` and `" Spain "` are 
  the same team, always stored and shown as `"Spain"`. Each word is capitalised,
  also after a hyphen: `"Guinea-Bissau"`.
     - Null or blank names, or the same team on both sides, throw
  `IllegalArgumentException`.
  -  - Cost: `"Spain"` and `"spain"` are different teams.
  -  - Rejected: case-insensitive matching.
  +  - Cost: `"USA"` becomes `"Usa"`; there are no special cases.
  +  - Rejected: case-sensitive names, where `"Spain"` and `"spain"` are 
  different teams.

  Suggestions (not in the draft)
  - More names pay the "Usa" cost: "DR Congo" becomes "Dr Congo", and "Bosnia
    and Herzegovina" becomes "Bosnia And Herzegovina". You could add one of
    these to the README cost line.
  - Extra spaces inside a name: your rules don't cover "South  Korea" with two
    spaces, so it would be a different team from "South Korea". You could accept
    that as a cost or collapse the spaces.
  - Test 1 message: the exception names the team as typed until test 3
    normalises it. I'd start "SPAIN" first and then try "Spain", so the message
    is "Spain is already playing" both before and after, and the test never
    needs changing.
  - Steps 3 and 4: the two new tests will probably pass right away, because
    building a Match already normalises the names. We can settle that at the
    stop before step 3.

  Should I apply this to the plan, QA checklist and README as drafted, and
  commit it as docs(plan): treat team names as case-insensitive?

❯ Yes, apply the docs change with these additions:                              
                                                                                
  D11 (plan and README)                                                         
  - Runs of whitespace inside a name become one space: "South  Korea" is the    
  same team as "South Korea".                                                   
  - Cost: also mention that "DR Congo" becomes "Dr Congo".                      
                                                                                
  New step 2 test (plan and QA checklist)                                       
  - should_collapse_spaces_when_team_name_has_extra_spaces_inside               
  - Put it right before should_capitalise_team_names_when_match_started, so it  
  starts Red.                                                                   
  - Check both sides and compare home() and away() with plain strings.          
                                                                                
  Commit it all as docs(plan): treat team names as case-insensitive.            
                                                                                
  Then write should_throw_team_already_playing_when_name_case_differs:          
  - Start with "SPAIN", then try "Spain", as you suggested.                     
  - Cover both sides: the playing team as home and as away, in the started      
  match and in the new one.                                                     
  - Assert the message too.                                                     
                                                                                
  Show me Red and the minimal Green, then wait for my OK.                       
  Don't start step 3 (update the score) without asking me. Before it, we'll     
  decide what to do with the update and finish tests that may pass right away.  
  Don't push.                                                                   

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git status -sb
      S=<scratchpad>/docs-draft…)
  ⎿  ## feat/start-match-rules
     diff --git a/README.md b/README.md
     index cd0740d..94b9383 100644
     … +71 lines (ctrl+o to expand)
  ⎿  Updated README.md +4 -4
      45  | D16 | `Match` is a record; a score change creates a new objec
          t | Immutable, with `equals`/`hashCode` for free | – |
      46  | D16 | `ScoreBoard` is a sealed interface; `ScoreBoard.inMemor
          y()` creates the board and the implementation is hidden | The i
          mplementation can change without breaking callers. No outside i
          mplementations, so adding the fifth operation is not a breaking
           change | Public interface plus public implementation (the inte
          rface only mirrors the class); a single class without an interf
          ace (extracting one later would break callers) |
      47  | D21 | Rematches are allowed | A finished match leaves the boa
          rd; the new one gets a new start number | Forbidding them |
      48 -| D22 | Public API: `ScoreBoard`, `Match`, `MatchNotFoundExcept
         -ion`, `TeamAlreadyPlayingException` | See D16 | – |            
      48 +| D22 | Public API: `ScoreBoard`, `Match`, and in the `exceptio
         +ns` subpackage `MatchNotFoundException`, `TeamAlreadyPlayingExc
         +eption` | See D16 | – |                                        
      49 
      50  ## Trade-offs made
      51 
     ...
      53    - Cost: no start time is stored.
      54    - Rejected: an injectable `Clock`.
      55    - The start number stays inside the board and survives score
          updates. Rejected: a component of `Match`, which would expose i
          t through the accessor, the constructor and `equals`.
      56 -- **Names are stripped but case-sensitive (D11).** `" Spain"` a
         -nd `"Spain"` cannot become two teams by accident, and the keys 
         -stay simple.                                                   
      56 +- **Names are normalised (D11).** `"spain"`, `"SPAIN"` and `" S
         +pain "` are the same team, always stored and shown as `"Spain"`
         +. Each word is capitalised, also after a hyphen: `"Guinea-Bissa
         +u"`. Extra spaces inside a name become one: `"South  Korea"` is
         + `"South Korea"`.                                              
      57    - Null or blank names, or the same team on both sides, throw
          `IllegalArgumentException`.
      58 -  - Cost: `"Spain"` and `"spain"` are different teams.         
      59 -  - Rejected: case-insensitive matching.                       
      58 +  - Cost: `"USA"` becomes `"Usa"` and `"DR Congo"` becomes `"Dr
         + Congo"`; there are no special cases.                          
      59 +  - Rejected: case-sensitive names, where `"Spain"` and `"spain
         +"` are different teams.                                        
      60  - **Thread-safe with one lock (D14).** The board is thread-safe
          : every operation runs under one private lock, so checking whet
          her a team is playing and adding the match happen as one step.
          Simple and correct at this scale.
      61    - Rejected: `synchronized` methods, because callers could loc
          k the board from outside.
      62    - Rejected: `ConcurrentHashMap`, because it cannot make the c
          heck and the add one step.
  ⎿  Updated docs/plan.md +14 -4
      68  | D8 (from O10) | Build independent of the local machine: `mave
          n.compiler.release=25` instead of source/target; Maven Enforcer
           requiring Java 25+ and a minimum Maven version; plugin and lib
          rary versions kept in `<properties>`; CI build on JDK 25; no to
          olchains. |
      69  | D9 (from O2) | Starting a match is rejected if either team is
           already in a match in progress. Covers duplicate matches. |
      70  | D10 (from O3) | A match is identified by the ordered pair (ho
          me, away); a swapped order is a different match. |
      71 -| D11 (from O4) | Team names are stripped of leading and traili
         -ng whitespace and compared case-sensitively. Rationale: " Spain
         -" and "Spain" cannot become two teams by accident, and case-sen
         -sitive names keep the keys simple. Alternative: case-insensitiv
         -e matching. Because names are case-sensitive, "Spain" and "spai
         -n" are different teams; this will be noted in "Trade-offs made"
         - in `README.md`. Null or blank team names and the same team on 
         -both sides throw `IllegalArgumentException`. State conflicts us
         -e two custom exceptions: `MatchNotFoundException` and `TeamAlre
         -adyPlayingException`. |                                        
      71 +| D11 (from O4) | Team names are normalised in the `Match` cons
         +tructor, not in `toString()`: leading and trailing whitespace i
         +s stripped, runs of whitespace inside a name become one space, 
         +then each word (split on a space or a hyphen) is capitalised an
         +d the rest is lower case, using `Locale.ROOT`. "spain", "SPAIN"
         + and " Spain " are the same team, always stored and shown as "S
         +pain"; "South  Korea" is the same team as "South Korea". Ration
         +ale: one team cannot enter the board twice because of case or s
         +pacing, and names always look the same. Cost: "USA" becomes "Us
         +a" and "DR Congo" becomes "Dr Congo"; there are no special case
         +s. This will be noted in "Trade-offs made" in `README.md`. Alte
         +rnative: case-sensitive names, where "Spain" and "spain" are di
         +fferent teams. Null or blank team names and the same team on bo
         +th sides throw `IllegalArgumentException`. State conflicts use 
         +two custom exceptions: `MatchNotFoundException` and `TeamAlread
         +yPlayingException`. |                                          
      72  | D12 (from O5) | Negative scores throw `IllegalArgumentExcepti
          on`. A score may decrease, e.g. from 3:2 to 2:2 after VAR. |
      73  | D13 (from O6) | An operation on an unknown match throws `Matc
          hNotFoundException`, to avoid silent errors. |
      74  | D14 (from O7) | The scoreboard is thread-safe: every operatio
          n runs under one private lock. Rationale: checking whether a te
          am is playing and adding the match happen as one step, callers
          cannot lock the board from outside, and one lock is simple and
          correct at this scale. Alternatives: `synchronized` methods, wh
          ich lock on `this`, so external code could take the lock; `Conc
          urrentHashMap`, which cannot make the check and the add one ste
          p. |
     ...
      79  | D19 (from O12) | No formatter or linter for now; `.editorconf
          ig` covers the basics. |
      80  | D20 (from O13) | Plain JAR only, no sources or Javadoc jars.
          |
      81  | D21 (from O14) | Rematches are allowed after a match has fini
          shed. A finished match leaves the board; the new one gets a new
           start number. |
      82 -| D22 (from O17) | Package `com.simplelibrary.scoreboard`. Publ
         -ic API: `ScoreBoard`, `Match`, `MatchNotFoundException`, `TeamA
         -lreadyPlayingException`. Package-private: `InMemoryScoreBoard` 
         -(D16). |                                                       
      82 +| D22 (from O17) | Package `com.simplelibrary.scoreboard`, with
         + the exceptions in `com.simplelibrary.scoreboard.exceptions`. P
         +ublic API: `ScoreBoard`, `Match`, `MatchNotFoundException`, `Te
         +amAlreadyPlayingException`. Package-private: `InMemoryScoreBoar
         +d` (D16). |                                                    
      83  | D23 (from O9) | Classpath only, no `module-info`; revisit if
          the library grows. |
      84  | — | Test naming convention: `should_X_when_Y`. |
      85 
     ...
       92      List<Match> getSummary();
       93      /* ... */
       94  }
       95 -public record Match(String home, String away, int homeScore, i
          -nt awayScore) { /* ... */ }                                   
       95 +public record Match(String home, String away, int homeScore, i
          +nt awayScore) {                                               
       96 +    public Match { /* validates and normalises the names (D11)
          + */ }                                                         
       97 +    /* ... */                                                 
       98 +}                                                             
       99  final class InMemoryScoreBoard implements ScoreBoard {
      100      private record Entry(Match match, long startNumber) { /* .
           .. */ }
      101      /* ... */
      102  }
      103 +                                                              
      104 +// package com.simplelibrary.scoreboard.exceptions            
      105  public class MatchNotFoundException extends IllegalStateExcept
           ion { /* ... */ }
      106  public class TeamAlreadyPlayingException extends IllegalStateE
           xception { /* ... */ }
      107  ```
     ...
      147  - `should_throw_illegal_argument_when_starting_with_blank_team
           _name` (D11)
      148  - `should_throw_illegal_argument_when_starting_with_same_team_
           on_both_sides` (D11)
      149  - `should_throw_team_already_playing_when_either_team_is_in_pr
           ogress` (D9)
      145 -- `should_treat_teams_as_different_when_name_case_differs` (D1
          -1)                                                            
      150 +- `should_throw_team_already_playing_when_name_case_differs` (
          +D9, D11)                                                      
      151 +- `should_throw_illegal_argument_when_team_names_differ_only_i
          +n_case` (D11)                                                 
      152 +- `should_collapse_spaces_when_team_name_has_extra_spaces_insi
          +de` (D11)                                                     
     … +18 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +6 -1
      14    - [x] `should_throw_illegal_argument_when_starting_with_blank
          _team_name`
      15    - [x] `should_throw_illegal_argument_when_starting_with_same_
          team_on_both_sides`
      16    - [x] `should_throw_team_already_playing_when_either_team_is_
          in_progress`
      17 -  - [ ] `should_treat_teams_as_different_when_name_case_differs
         -`                                                              
      17 +  - [ ] `should_throw_team_already_playing_when_name_case_diffe
         +rs`                                                            
      18 +  - [ ] `should_throw_illegal_argument_when_team_names_differ_o
         +nly_in_case`                                                   
      19 +  - [ ] `should_collapse_spaces_when_team_name_has_extra_spaces
         +_inside`                                                       
      20 +  - [ ] `should_capitalise_team_names_when_match_started`      
      21    - [ ] `should_format_match_like_brief_when_converted_to_strin
          g`
      22    - [ ] `should_throw_when_caller_modifies_summary`
      23    - [ ] `should_keep_returned_summary_unchanged_when_board_chan
          ges_later`
      24  - [ ] **3. Update the score**
      25    - [ ] `should_show_new_score_when_score_updated`
      26 +  - [ ] `should_update_match_when_name_has_different_case_or_pa
         +dding`                                                         
      27    - [ ] `should_throw_illegal_argument_when_score_is_negative`
      28    - [ ] `should_throw_illegal_argument_when_updating_with_null_
          team_name`
      29    - [ ] `should_throw_illegal_argument_when_updating_with_blank
          _team_name`
     ...
      34    - [ ] `should_throw_match_not_found_when_team_order_is_swappe
          d`
      35  - [ ] **4. Finish a match**
      36    - [ ] `should_remove_match_when_finished`
      37 +  - [ ] `should_finish_match_when_name_has_different_case_or_pa
         +dding`                                                         
      38    - [ ] `should_throw_illegal_argument_when_finishing_with_null
          _team_name`
      39    - [ ] `should_throw_illegal_argument_when_finishing_with_blan
          k_team_name`
      40    - [ ] `should_throw_illegal_argument_when_finishing_with_same
          _team_on_both_sides`

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(sed -i '' 's/; "South  Korea" is the same team as "South Korea"\./;
      `"South  Korea"` is the same team as `"South Korea"`./' docs/plan.md &&
      grep -c '`"South  Ko…)
  ⎿  1
     5:25PM INF 0 commits scanned.
     5:25PM INF scanned ~2889 bytes (2.89 KB) in 22ms
     … +66 lines (ctrl+o to expand)
  ⎿  Updated docs/plan.md +1 -1
      68  | D8 (from O10) | Build independent of the local machine: `mave
          n.compiler.release=25` instead of source/target; Maven Enforcer
           requiring Java 25+ and a minimum Maven version; plugin and lib
          rary versions kept in `<properties>`; CI build on JDK 25; no to
          olchains. |
      69  | D9 (from O2) | Starting a match is rejected if either team is
           already in a match in progress. Covers duplicate matches. |
      70  | D10 (from O3) | A match is identified by the ordered pair (ho
          me, away); a swapped order is a different match. |
      71 -| D11 (from O4) | Team names are normalised in the `Match` cons
         -tructor, not in `toString()`: leading and trailing whitespace i
         -s stripped, runs of whitespace inside a name become one space, 
         -then each word (split on a space or a hyphen) is capitalised an
         -d the rest is lower case, using `Locale.ROOT`. "spain", "SPAIN"
         - and " Spain " are the same team, always stored and shown as "S
         -pain"; "South  Korea" is the same team as "South Korea". Ration
         -ale: one team cannot enter the board twice because of case or s
         -pacing, and names always look the same. Cost: "USA" becomes "Us
         -a" and "DR Congo" becomes "Dr Congo"; there are no special case
         -s. This will be noted in "Trade-offs made" in `README.md`. Alte
         -rnative: case-sensitive names, where "Spain" and "spain" are di
         -fferent teams. Null or blank team names and the same team on bo
         -th sides throw `IllegalArgumentException`. State conflicts use 
         -two custom exceptions: `MatchNotFoundException` and `TeamAlread
         -yPlayingException`. |                                          
      71 +| D11 (from O4) | Team names are normalised in the `Match` cons
         +tructor, not in `toString()`: leading and trailing whitespace i
         +s stripped, runs of whitespace inside a name become one space, 
         +then each word (split on a space or a hyphen) is capitalised an
         +d the rest is lower case, using `Locale.ROOT`. "spain", "SPAIN"
         + and " Spain " are the same team, always stored and shown as "S
         +pain"; `"South  Korea"` is the same team as `"South Korea"`. Ra
         +tionale: one team cannot enter the board twice because of case 
         +or spacing, and names always look the same. Cost: "USA" becomes
         + "Usa" and "DR Congo" becomes "Dr Congo"; there are no special 
         +cases. This will be noted in "Trade-offs made" in `README.md`. 
         +Alternative: case-sensitive names, where "Spain" and "spain" ar
         +e different teams. Null or blank team names and the same team o
         +n both sides throw `IllegalArgumentException`. State conflicts 
         +use two custom exceptions: `MatchNotFoundException` and `TeamAl
         +readyPlayingException`. |                                      
      72  | D12 (from O5) | Negative scores throw `IllegalArgumentExcepti
          on`. A score may decrease, e.g. from 3:2 to 2:2 after VAR. |
      73  | D13 (from O6) | An operation on an unknown match throws `Matc
          hNotFoundException`, to avoid silent errors. |
      74  | D14 (from O7) | The scoreboard is thread-safe: every operatio
          n runs under one private lock. Rationale: checking whether a te
          am is playing and adding the match happen as one step, callers
          cannot lock the board from outside, and one lock is simple and
          correct at this scale. Alternatives: `synchronized` methods, wh
          ich lock on `this`, so external code could take the lock; `Conc
          urrentHashMap`, which cannot make the check and the add one ste
          p. |
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +16
      70                  .isInstanceOf(TeamAlreadyPlayingException.class
          )
      71              .hasMessage(playingTeam + " is already playing");
      72      }
      73 +                                                               
      74 +    @ParameterizedTest                                         
      75 +    @CsvSource({                                               
      76 +        "SPAIN, Brazil, Spain, Italy",                         
      77 +        "SPAIN, Brazil, Italy, Spain",                         
      78 +        "Brazil, SPAIN, Spain, Italy",                         
      79 +        "Brazil, SPAIN, Italy, Spain"                          
      80 +    })                                                         
      81 +    void should_throw_team_already_playing_when_name_case_diffe
         +rs(                                                            
      82 +        String startedHome, String startedAway, String home, St
         +ring away) {                                                   
      83 +        board.startMatch(startedHome, startedAway);            
      84 +                                                               
      85 +        assertThatThrownBy(() -> board.startMatch(home, away)) 
      86 +            .isInstanceOf(TeamAlreadyPlayingException.class)   
      87 +            .hasMessage("Spain is already playing");           
      88 +    }                                                          
      89  }

  Called ccd_turn, ran 1 shell command (ctrl+o to expand)

⏺ The docs change is committed as 33b6b53 with your additions, and the first new
  test is Red. Nothing is pushed.

  Red, not committed (ScoreBoardTest.java:81
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:81)):

  @ParameterizedTest
  @CsvSource({
      "SPAIN, Brazil, Spain, Italy",
      "SPAIN, Brazil, Italy, Spain",
      "Brazil, SPAIN, Spain, Italy",
      "Brazil, SPAIN, Italy, Spain"
  })
  void should_throw_team_already_playing_when_name_case_differs(
      String startedHome, String startedAway, String home, String away) {
      board.startMatch(startedHome, startedAway);

      assertThatThrownBy(() -> board.startMatch(home, away))
          .isInstanceOf(TeamAlreadyPlayingException.class)
          .hasMessage("Spain is already playing");
  }

  Tests run: 17, Failures: 4
  should_throw_team_already_playing_when_name_case_differs:85  Expecting code to
  raise a throwable.  (all 4 rows)

  The rows cover Spain at home and away, in both the started match and the new
  one. All four fail because the board treats "SPAIN" and "Spain" as different
  teams and starts the second match.

  Proposed minimal Green, one line in InMemoryScoreBoard.java:23
  (src/main/java/com/simplelibrary/scoreboard/InMemoryScoreBoard.java:23):

  -            if (match.home().equals(team) || match.away().equals(team)) {
  +            if (match.home().equalsIgnoreCase(team) || 
  match.away().equalsIgnoreCase(team)) {

  In a scratch copy, ./mvnw verify passes with this change and every line and
  branch is covered. The line goes back to equals in the Refactor commit, once
  the constructor normalises names.

  I won't start step 3 without asking you; we'll first decide what to do with
  the update and finish tests that may pass right away.

  Should I apply this one-line change, run ./mvnw verify, tick the checklist and
  commit it with the test as feat(match-start): reject a playing team when name
  case differs?

❯ Yes, I applied smallest green change now the code and the checklist tick      
  together with that message. Don't push yet. I committed it myself.            
                                                                                
  Then write the next test,                                                     
  should_throw_illegal_argument_when_team_names_differ_only_in_case. Show me    
  Red and the minimal Green, then wait for my OK.                               

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index ea4d3ee..42f3e41 100644
     … +52 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +11
       86              .isInstanceOf(TeamAlreadyPlayingException.class)
       87              .hasMessage("Spain is already playing");
       88      }
       89 +                                                              
       90 +    @ParameterizedTest                                        
       91 +    @CsvSource({                                              
       92 +        "Spain, SPAIN",                                       
       93 +        "SPAIN, Spain"                                        
       94 +    })                                                        
       95 +    void should_throw_illegal_argument_when_team_names_differ_
          +only_in_case(String home, String away) {                      
       96 +        assertThatIllegalArgumentException()                  
       97 +            .isThrownBy(() -> board.startMatch(home, away))   
       98 +            .withMessage("A team cannot play against itself");
       99 +    }                                                         
      100  }

⏺ The same-team name-case test is written and Red. Your commit 060d522 is in
  place, and ./mvnw verify passed on it first. Its message is "throw team
  already playing even when case differs" rather than the one I suggested, which
  is fine as it stands.

  Red, not committed (ScoreBoardTest.java:95
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:95)):

  @ParameterizedTest
  @CsvSource({
      "Spain, SPAIN",
      "SPAIN, Spain"
  })
  void should_throw_illegal_argument_when_team_names_differ_only_in_case(String
  home, String away) {
      assertThatIllegalArgumentException()
          .isThrownBy(() -> board.startMatch(home, away))
          .withMessage("A team cannot play against itself");
  }

  Tests run: 19, Failures: 2
  should_throw_illegal_argument_when_team_names_differ_only_in_case:97  
  Expecting code to raise a throwable.  (both rows)

  Both rows fail because Match still compares with equals, so Spain can play
  SPAIN. The message check makes sure it's the same-team rule that rejects the
  names, not the null or blank check.

  Proposed minimal Green, one line in Match.java:14
  (src/main/java/com/simplelibrary/scoreboard/Match.java:14):

  -        if (home.equals(away)) {
  +        if (home.equalsIgnoreCase(away)) {

  In a scratch copy, ./mvnw verify passes with this change and every line and
  branch is covered. Like the board's check, this line goes back to equals in
  the Refactor commit.

  Should I apply this one-line change, run ./mvnw verify, tick the checklist and
  commit it with the test as feat(match-start): reject the same team when name 
  case differs?

❯ Yes, apply it, run ./mvnw verify, and if it is green, commit the test, the    
  code and the checklist tick together with that message. Don't push.           
                                                                                
  Then write the next test,                                                     
  should_collapse_spaces_when_team_name_has_extra_spaces_inside:                
  - Check both sides, e.g. "South  Korea" and "Costa   Rica".                   
  - Compare home() and away() with plain strings, not with new Match(...).      
                                                                                
  Show me Red and the minimal Green, then wait for my OK.                       

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git status -sb && sed -i ''
      's/home\.equals(away)/home.equalsIgnoreCase(away)/'
      src/main/java/com/simplelibrary/scoreboard/Match.java && sed -i '' 's/- \[
      \] `s…)
  ⎿  ## feat/start-match-rules
      M src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     diff --git a/docs/QA-checklist.md b/docs/QA-checklist.md
     … +32 lines (ctrl+o to expand)
  ⎿  Updated src/main/java/com/simplelibrary/scoreboard/Match.java +1 -1
      11          }
      12          home = home.strip();
      13          away = away.strip();
      14 -        if (home.equals(away)) {                               
      14 +        if (home.equalsIgnoreCase(away)) {                     
      15              throw new IllegalArgumentException("A team cannot p
          lay against itself");
      16          }
      17      }
  ⎿  Updated docs/QA-checklist.md +1 -1
      15    - [x] `should_throw_illegal_argument_when_starting_with_same_
          team_on_both_sides`
      16    - [x] `should_throw_team_already_playing_when_either_team_is_
          in_progress`
      17    - [x] `should_throw_team_already_playing_when_name_case_diffe
          rs`
      18 -  - [ ] `should_throw_illegal_argument_when_team_names_differ_o
         -nly_in_case`                                                   
      18 +  - [x] `should_throw_illegal_argument_when_team_names_differ_o
         +nly_in_case`                                                   
      19    - [ ] `should_collapse_spaces_when_team_name_has_extra_spaces
          _inside`
      20    - [ ] `should_capitalise_team_names_when_match_started`
      21    - [ ] `should_format_match_like_brief_when_converted_to_strin
          g`

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git add docs/QA-checklist.md
      src/main/java/com/simplelibrary/scoreboard/Match.java
      src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java && git
      commit…)
  ⎿  5:35PM INF 0 commits scanned.
     5:35PM INF scanned ~491 bytes (491 bytes) in 38.7ms
     5:35PM INF no leaks found
     … +77 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +8
       97              .isThrownBy(() -> board.startMatch(home, away))
       98              .withMessage("A team cannot play against itself");
       99      }
      100 +                                                              
      101 +    @Test                                                     
      102 +    void should_collapse_spaces_when_team_name_has_extra_space
          +s_inside() {                                                  
      103 +        Match started = board.startMatch("South  Korea", "Cost
          +a   Rica");                                                   
      104 +                                                              
      105 +        assertThat(started.home()).isEqualTo("South Korea");  
      106 +        assertThat(started.away()).isEqualTo("Costa Rica");   
      107 +    }                                                         
      108  }

⏺ The same-team Green is committed as d5864ab (test, code and checklist tick)
  after ./mvnw verify passed. The extra-spaces test is now Red. Nothing is
  pushed.

  Red, not committed (ScoreBoardTest.java:102
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:102)):

  @Test
  void should_collapse_spaces_when_team_name_has_extra_spaces_inside() {
      Match started = board.startMatch("South  Korea", "Costa   Rica");

      assertThat(started.home()).isEqualTo("South Korea");
      assertThat(started.away()).isEqualTo("Costa Rica");
  }

  Tests run: 20, Failures: 1
  should_collapse_spaces_when_team_name_has_extra_spaces_inside:105
  expected: "South Korea"
   but was: "South  Korea"

  The run stops at the home side. In a scratch copy I fixed only home, and the
  test then failed on "Costa   Rica", so both sides are really checked.

  Proposed minimal Green, two lines in Match.java:12
  (src/main/java/com/simplelibrary/scoreboard/Match.java:12):

  -        home = home.strip();
  -        away = away.strip();
  +        home = home.strip().replaceAll("\\s+", " ");
  +        away = away.strip().replaceAll("\\s+", " ");

  With both lines in the scratch copy, ./mvnw verify passes and every line and
  branch is covered.

  - Tabs: I used \\s+ because D11 says "runs of whitespace", so tabs collapse
    too. The test only covers spaces; I can add a tab case if you want that
    checked.
  - Duplication: the two lines now repeat the same steps. The capitalisation
    test comes next and needs a shared helper anyway, so I'd leave them as they
    are here.

  Should I apply these two lines, run ./mvnw verify, tick the checklist and
  commit it with the test as feat(match-start): collapse extra spaces inside 
  team names?

❯ Test failed in RED phase as expected. I applied strip with replace for        
  multiple spaces inside. Now it passed. Comitted as feat(match-start):         
  collapse extra spaces inside team names. Please proceed with next test in     
  step 2.                                                                       

  Called ccd_turn 2 times, ran 1 shell command, no result recorded for 1 other call (ctrl+o to expand)
  ⎿  $ python3 - <<'EOF'
     p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…
  ⎿  Interrupted · What should Claude do instead?

❯ I stopped you because your check script was stuck: a bare "cat > /tmp/null"   
  was waiting for input. Remove that line.                                      
                                                                                
  The test should_capitalise_team_names_when_match_started is already in        
  ScoreBoardTest.java, so don't add it again. Run it, show me Red and the       
  minimal Green, then wait for my OK. Don't commit or push.                     

  Called ccd_turn 2 times, ran 2 shell commands (ctrl+o to expand)

⏺ The capitalisation test is Red on all four rows. Sorry about the stuck script:
  I removed that line and deleted the empty /tmp/null file it had created. The
  test is in the file once, and nothing is committed or pushed.

  Red (ScoreBoardTest.java:116
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:116)):

  @ParameterizedTest
  @CsvSource({
      "spain, guinea-bissau, Spain, Guinea-Bissau",
      "guinea-bissau, spain, Guinea-Bissau, Spain",
      "SPAIN, south korea, Spain, South Korea",
      "south korea, SPAIN, South Korea, Spain"
  })
  void should_capitalise_team_names_when_match_started(
      String home, String away, String expectedHome, String expectedAway) {
      Match started = board.startMatch(home, away);

      assertThat(started.home()).isEqualTo(expectedHome);
      assertThat(started.away()).isEqualTo(expectedAway);
  }

  Tests run: 24, Failures: 4
  [1] expected: "Spain"          but was: "spain"
  [2] expected: "Guinea-Bissau"  but was: "guinea-bissau"
  [3] expected: "Spain"          but was: "SPAIN"
  [4] expected: "South Korea"    but was: "south korea"

  Each of your four names appears once at home and once away.

  Proposed minimal Green, only in Match.java
  (src/main/java/com/simplelibrary/scoreboard/Match.java:12):

  +import java.util.Locale;
  +import java.util.regex.Pattern;
  +
   public record Match(String home, String away, int homeScore, int awayScore) {

  +    private static final Pattern WORD_START = Pattern.compile("(^|[ 
  -])\\p{L}");
  +
       public Match {
           ...
  -        home = home.strip().replaceAll("\\s+", " ");
  -        away = away.strip().replaceAll("\\s+", " ");
  +        home = normalise(home);
  +        away = normalise(away);
           ...
       }
  +
  +    private static String normalise(String name) {
  +        String lowerCase = name.strip().replaceAll("\\s+", " 
  ").toLowerCase(Locale.ROOT);
  +        return WORD_START.matcher(lowerCase)
  +            .replaceAll(wordStart -> 
  wordStart.group().toUpperCase(Locale.ROOT));
  +    }
   }

  It lower-cases the whole name, then capitalises the first letter and any
  letter after a space or hyphen. In a scratch copy, ./mvnw verify passes and
  every line and branch is covered.

  - Next, the Refactor commit: I also tried changing both equalsIgnoreCase
    checks back to equals on top of this Green, and everything still passes.
    I'll show you that as its own step.
  - Another name that pays the cost: "Côte d'Ivoire" becomes "Côte D'ivoire",
    because an apostrophe doesn't start a new word under your rule. You may want
    to add it to the README cost line.

  Should I apply this Green, run ./mvnw verify, tick the checklist and commit it
  with the test as feat(match-start): capitalise team names?

❯ I used my WORD_START with (?:...) because it’s immediately clear that the     
  parentheses are only there to group the elements. Made a commit myself. Dont  
  push anything                                                                 
                                                                                
  Proceed with test "should_format_match_like_brief_when_converted_to_string"   
  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index 4c88fdc..2fb09c7 100644
     … +72 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +10
      120          assertThat(started.home()).isEqualTo(expectedHome);
      121          assertThat(started.away()).isEqualTo(expectedAway);
      122      }
      123 +                                                              
      124 +    @ParameterizedTest                                        
      125 +    @CsvSource({                                              
      126 +        "uruguay, ITALY, 6, 6, Uruguay 6 – Italy 6",          
      127 +        "Spain, Brazil, 10, 2, Spain 10 – Brazil 2"           
      128 +    })                                                        
      129 +    void should_format_match_like_brief_when_converted_to_stri
          +ng(                                                           
      130 +        String home, String away, int homeScore, int awayScore
          +, String expected) {                                          
      131 +        assertThat(new Match(home, away, homeScore, awayScore)
          +).hasToString(expected);                                      
      132 +    }                                                         
      133  }

⏺ The match-format test is Red on both rows. Your commit 82d4d35 passed ./mvnw 
  verify first, and (?:...) is clearer, agreed.

  Red, not committed (ScoreBoardTest.java:129
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:129)):

  @ParameterizedTest
  @CsvSource({
      "uruguay, ITALY, 6, 6, Uruguay 6 – Italy 6",
      "Spain, Brazil, 10, 2, Spain 10 – Brazil 2"
  })
  void should_format_match_like_brief_when_converted_to_string(
      String home, String away, int homeScore, int awayScore, String expected) {
      assertThat(new Match(home, away, homeScore,
  awayScore)).hasToString(expected);
  }

  Tests run: 26, Failures: 2
  [1] expected "Uruguay 6 – Italy 6"  but was "Match[home=Uruguay, away=Italy, 
  homeScore=6, awayScore=6]"
  [2] expected "Spain 10 – Brazil 2"  but was "Match[home=Spain, away=Brazil, 
  homeScore=10, awayScore=2]"

  I added the Spain row to the one you specified. With 6 and 6, the test would
  still pass if the two scores were swapped.

  Proposed minimal Green, in Match.java
  (src/main/java/com/simplelibrary/scoreboard/Match.java:8):

       private static final Pattern WORD_START = Pattern.compile("(?:^|[
  -])\\p{L}");
  +    private static final String SEPARATOR = " \u2013 "; // en dash
   ...
  +    @Override
  +    public String toString() {
  +        return home + " " + homeScore + SEPARATOR + away + " " + awayScore;
  +    }

  The constant follows D16, and \u2013 can't be mistaken for a hyphen. The test
  spells out the dash itself, so it would catch a wrong constant.

  This changes visible behaviour, so I'd add one line to the README usage
  example in the same commit:

  System.out.println(started); // Mexico 0 – Canada 0

  In a scratch copy, ./mvnw verify passes with the code change and every line
  and branch is covered.

  Still open: the Refactor commit. You planned it right after the capitalisation
  test, but both checks still use equalsIgnoreCase:

   Match.java:19
  -        if (home.equalsIgnoreCase(away)) {
  +        if (home.equals(away)) {
   InMemoryScoreBoard.java:23
  -            if (match.home().equalsIgnoreCase(team) || 
  match.away().equalsIgnoreCase(team)) {
  +            if (match.home().equals(team) || match.away().equals(team)) {

  I'd commit it first, so it stays separate from this Green. The scratch copy
  also passes with both changes together.

  Should I commit the refactor as refactor(match-start): compare normalised 
  names with equals, then this Green with the README line and checklist tick as
  feat(match-start): format a match as text?

❯ Yes, in two commits:                                                          
                                                                                
  1. The Green with the test, the README line and the checklist tick. Run       
  ./mvnw verify in the project first.                                           
     Then apply another commit after refactoring mentioned segments             
  1. The refactor, only Match.java and InMemoryScoreBoard.java. The new test is 
  still Red in the working tree, so verify the refactor in a scratch copy       
  without it. Don't include the test in this commit.                            
                                                                                
  Use the messages you proposed. Don't push.                                    
                                                                                
  Then write the next test, should_throw_when_caller_modifies_summary. For the  
  minimal Green use Collections.unmodifiableList, not List.copyOf, so the       
  snapshot test after it can still start Red. Show me Red and the minimal       
  Green, then wait for my OK.                                                   

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git status -sb && git diff --stat && python3 - <<'EOF'
      def sub(p,pairs):…)
  ⎿  ## feat/start-match-rules
      M docs/QA-checklist.md
      M src/main/java/com/simplelibrary/scoreboard/Match.java
     … +83 lines (ctrl+o to expand)
  ⎿  Updated src/main/java/com/simplelibrary/scoreboard/Match.java +6
       6  public record Match(String home, String away, int homeScore, in
          t awayScore) {
       7 
       8      private static final Pattern WORD_START = Pattern.compile("
          (?:^|[ -])\\p{L}");
       9 +    private static final String SEPARATOR = " \u2013 "; // en d
         +ash                                                            
      10      private static final String SEPARATOR = " \u2013 ";
      11 
      12      public Match {
     ...
      23          }
      24      }
      25 
      26 +    @Override                                                  
      27 +    public String toString() {                                 
      28 +        return home + " " + homeScore + SEPARATOR + away + " " 
         ++ awayScore;                                                   
      29 +    }                                                          
      30 +                                                               
      31      private static String normalise(String name) {
      32          String lowerCase = name.strip().replaceAll("\\s+", " ")
          .toLowerCase(Locale.ROOT);
      33          return WORD_START.matcher(lowerCase)
  ⎿  Updated README.md +1
      22  ScoreBoard board = ScoreBoard.inMemory();
      23 
      24  Match started = board.startMatch("Mexico", "Canada"); // starts
           at 0-0
      25 +System.out.println(started); // Mexico 0 – Canada 0            
      26 
      27  List<Match> summary = board.getSummary(); // contains the start
          ed match
      28  ```

⏺ You had already applied the Green and the tick, so my edit duplicated them in
  Match.java. I'm removing my copy and keeping yours exactly as you wrote it.

⏺ Bash(python3 - <<'EOF'
      p='src/main/java/com/simplelibrary/scoreboard/Match.java'…)
  ⎿  diff --git a/README.md b/README.md
     index 94b9383..3b0a37c 100644
     --- a/README.md
     … +52 lines (ctrl+o to expand)
  ⎿  Updated src/main/java/com/simplelibrary/scoreboard/Match.java -6
       6  public record Match(String home, String away, int homeScore, in
          t awayScore) {
       7 
       8      private static final Pattern WORD_START = Pattern.compile("
          (?:^|[ -])\\p{L}");
       9 -    private static final String SEPARATOR = " \u2013 "; // en d
         -ash                                                            
       9      private static final String SEPARATOR = " \u2013 ";
      10 
      11      public Match {
     ...
      22          }
      23      }
      24 
      26 -    @Override                                                  
      27 -    public String toString() {                                 
      28 -        return home + " " + homeScore + SEPARATOR + away + " " 
         -+ awayScore;                                                   
      29 -    }                                                          
      30 -                                                               
      25      private static String normalise(String name) {
      26          String lowerCase = name.strip().replaceAll("\\s+", " ")
          .toLowerCase(Locale.ROOT);
      27          return WORD_START.matcher(lowerCase)

⏺ Green and clean. Committing it, then the refactor, then the next test.

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(cd ~/IdeaProjects/live-scoreboard || exit 1
      git add README.md docs/QA-checklist.md
      src/main/java/com/simplelibrary/scoreboard/Match.java src/test/ja…)
  ⎿  8:29PM INF 0 commits scanned.
     8:29PM INF scanned ~703 bytes (703 bytes) in 30.6ms
     8:29PM INF no leaks found
     … +35 lines (ctrl+o to expand)
  ⎿  Updated src/main/java/com/simplelibrary/scoreboard/Match.java +1 -1
      17          }
      18          home = normalise(home);
      19          away = normalise(away);
      20 -        if (home.equalsIgnoreCase(away)) {                     
      20 +        if (home.equals(away)) {                               
      21              throw new IllegalArgumentException("A team cannot p
          lay against itself");
      22          }
      23      }
  ⎿  Updated
     src/main/java/com/simplelibrary/scoreboard/InMemoryScoreBoard.java +1
     -1
      20 
      21      private void requireNotPlaying(String team) {
      22          for (Match match : matches) {
      23 -            if (match.home().equalsIgnoreCase(team) || match.aw
         -ay().equalsIgnoreCase(team)) {                                 
      23 +            if (match.home().equals(team) || match.away().equal
         +s(team)) {                                                     
      24                  throw new TeamAlreadyPlayingException(team);
      25              }
      26          }

⏺ Bash(python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  diff --git a/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest
     .java b/src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     index 2fb09c7..1e919db 100644
     … +64 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +13
      10  import org.junit.jupiter.params.provider.CsvSource;
      11  import org.junit.jupiter.params.provider.ValueSource;
      12 
      13 +import java.util.List;                                         
      14 +                                                               
      15  class ScoreBoardTest {
      16 
      17      private final ScoreBoard board = ScoreBoard.inMemory();
     ...
      132          String home, String away, int homeScore, int awayScore
           , String expected) {
      133          assertThat(new Match(home, away, homeScore, awayScore)
           ).hasToString(expected);
      134      }
      135 +                                                              
      136 +    @Test                                                     
      137 +    void should_throw_when_caller_modifies_summary() {        
      138 +        Match started = board.startMatch("Mexico", "Canada"); 
      139 +        List<Match> summary = board.getSummary();             
      140 +                                                              
      141 +        assertThatThrownBy(() -> summary.add(new Match("Spain"
          +, "Brazil", 0, 0)))                                           
      142 +            .isInstanceOf(UnsupportedOperationException.class)
          +;                                                             
      143 +        assertThatThrownBy(() -> summary.remove(started))     
      144 +            .isInstanceOf(UnsupportedOperationException.class)
          +;                                                             
      145 +    }                                                         
      146  }

⏺ Both commits are in, and the summary test is Red. Nothing is pushed.

  ┌────────────────────────────────────────┬────────────────────────────────┐
  │                 Commit                 │            Content             │
  ├────────────────────────────────────────┼────────────────────────────────┤
  │ 356d496 feat(match-start): format a    │ Test, toString(), README line, │
  │ match as text                          │  checklist tick                │
  ├────────────────────────────────────────┼────────────────────────────────┤
  │ 5ced416 refactor(match-start): compare │ Only Match.java and            │
  │  normalised names with equals          │ InMemoryScoreBoard.java        │
  └────────────────────────────────────────┴────────────────────────────────┘

  You had already added toString() and the tick, so my edit briefly duplicated
  them. I removed my copy, kept yours, and ./mvnw verify passed before the
  commit. I committed the Green first, as you listed, so no Red test was left
  when I got to the refactor. I still verified the refactor in a scratch copy,
  this time with the format test in it, and it passed.

  Red, not committed (ScoreBoardTest.java:137
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:137)):

  @Test
  void should_throw_when_caller_modifies_summary() {
      Match started = board.startMatch("Mexico", "Canada");
      List<Match> summary = board.getSummary();

      assertThatThrownBy(() -> summary.add(new Match("Spain", "Brazil", 0, 0)))
          .isInstanceOf(UnsupportedOperationException.class);
      assertThatThrownBy(() -> summary.remove(started))
          .isInstanceOf(UnsupportedOperationException.class);
  }

  Tests run: 27, Failures: 1
  should_throw_when_caller_modifies_summary:141  Expecting code to raise a 
  throwable.

  It fails because getSummary() returns the board's own list, so a caller can
  add a match without any of the checks in startMatch.

  Proposed minimal Green, in InMemoryScoreBoard.java:31
  (src/main/java/com/simplelibrary/scoreboard/InMemoryScoreBoard.java:31):

  +import java.util.Collections;
   ...
  -        return matches;
  +        return Collections.unmodifiableList(matches);

  In a scratch copy, ./mvnw verify passes with this change and every line and
  branch is covered. I also checked that the snapshot test can still start Red:
  a summary taken after one start grows to two matches after a second start.

  Should I apply this change, run ./mvnw verify, tick the checklist and commit
  it with the test as feat(summary): return an unmodifiable list?

❯ I've applied minimal green code for unmodifiable collection of matches.       
  Commit the test, the code and the checklist tick with the message you         
  proposed. Don't push.                                                         

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(sed -i '' 's/- \[ \] `should_throw_when_caller_modifies_summary`/- [x]
      `should_throw_when_caller_modifies_summary`/' docs/QA-checklist.md && git
      diff -U0 docs/Q…)
  ⎿  diff --git a/docs/QA-checklist.md b/docs/QA-checklist.md
     index 7fb9909..e672784 100644
     --- a/docs/QA-checklist.md
     … +24 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      19    - [x] `should_collapse_spaces_when_team_name_has_extra_spaces
          _inside`
      20    - [x] `should_capitalise_team_names_when_match_started`
      21    - [x] `should_format_match_like_brief_when_converted_to_strin
          g`
      22 -  - [ ] `should_throw_when_caller_modifies_summary`            
      22 +  - [x] `should_throw_when_caller_modifies_summary`            
      23    - [ ] `should_keep_returned_summary_unchanged_when_board_chan
          ges_later`
      24  - [ ] **3. Update the score**
      25    - [ ] `should_show_new_score_when_score_updated`

⏺ The unmodifiable-summary Green is committed as 34cbf8f, feat(summary): return 
  an unmodifiable list. It contains the test, your code and the checklist tick,
  which I added because it was still open. ./mvnw verify passed first with all
  28 tests, the working tree is clean, and nothing is pushed.

  The refactor commit is now 8d46314 instead of 5ced416, because it was amended
  with a one-line README change. I left that as it is.

  One test is left in step 2:
  should_keep_returned_summary_unchanged_when_board_changes_later. It should
  start Red, because the summary is still a live view of the board's list. The
  minimal Green is List.copyOf(matches).

  Should I write that test and show you Red and the minimal Green?

❯ Write the last step 2 test                                                    
  should_keep_returned_summary_unchanged_when_board_changes_later. The minimal  
  Green is List.copyOf. Show me Red and the Green, then wait for my OK.         

  Called ccd_turn (ctrl+o to expand)

⏺ Bash(git status -sb && git log -1 --oneline && python3 - <<'EOF'
      p='src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java'…)
  ⎿  ## feat/start-match-rules
      M src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     34cbf8f feat(summary): return an unmodifiable list
     … +59 lines (ctrl+o to expand)
  ⎿  Updated src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java
     +10
      143          assertThatThrownBy(() -> summary.remove(started))
      144              .isInstanceOf(UnsupportedOperationException.class)
           ;
      145      }
      146 +                                                              
      147 +    @Test                                                     
      148 +    void should_keep_returned_summary_unchanged_when_board_cha
          +nges_later() {                                                
      149 +        Match first = board.startMatch("Mexico", "Canada");   
      150 +        List<Match> summary = board.getSummary();             
      151 +                                                              
      152 +        board.startMatch("Spain", "Brazil");                  
      153 +                                                              
      154 +        assertThat(summary).containsExactly(first);           
      155 +    }                                                         
      156  }

⏺ The build is failing on a missing semicolon in the previous test, which was
  already uncommitted before I started. I'll leave your file alone and only
  restore it in scratch copies to get the real Red and Green. · summary

  Called ccd_turn, ran 1 shell command (ctrl+o to expand)

⏺ The last step 2 test is Red, and List.copyOf turns it Green. I ran both in
  scratch copies, because your project doesn't compile right now.

  Missing semicolon: ScoreBoardTest.java:142
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:142), in the
  previous test, lost its closing ;. The edit was already uncommitted before I
  started, so I left it alone. The committed version is fine.

  -            .isInstanceOf(UnsupportedOperationException.class)
  +            .isInstanceOf(UnsupportedOperationException.class);

  Red, not committed (ScoreBoardTest.java:148
  (src/test/java/com/simplelibrary/scoreboard/ScoreBoardTest.java:148)):

  @Test
  void should_keep_returned_summary_unchanged_when_board_changes_later() {
      Match first = board.startMatch("Mexico", "Canada");
      List<Match> summary = board.getSummary();

      board.startMatch("Spain", "Brazil");

      assertThat(summary).containsExactly(first);
  }

  Tests run: 28, Failures: 1
  Expecting actual:
    [Mexico 0 – Canada 0, Spain 0 – Brazil 0]
  to contain exactly (and in same order):
    [Mexico 0 – Canada 0]

  It fails because unmodifiableList is only a read-only view of the board's
  list, so a later start still shows up in it.

  Minimal Green, in InMemoryScoreBoard.java:32
  (src/main/java/com/simplelibrary/scoreboard/InMemoryScoreBoard.java:32):

  -import java.util.Collections;
   ...
  -        return Collections.unmodifiableList(matches);
  +        return List.copyOf(matches);

  With this change ./mvnw verify passes and every line and branch is covered.
  The previous test stays Green too, because List.copyOf also returns an
  unmodifiable list.

  This commit finishes step 2, so I'd tick both this test and the "2. Start a
  match" heading in the checklist. After it, I'll stop for your decision on the
  update and finish tests before step 3.

  Should I restore the semicolon, apply List.copyOf, run ./mvnw verify, and
  commit it with the test and both ticks as feat(summary): return an immutable 
  snapshot?

❯ I already applied List.copyOf and restored the semicolon, so don't add them   
  again.                                                                        
                                                                                
  Make a commit feat(summary): return an immutable snapshot                     
  - Tick test in docs/QA-checklist.md.                                          
                                                                                
  I will export stop and wait for it afterwords make a draft in the AI.md       
  "Prompt history" entry for this session (goal, key prompt, result, my         
  changes). Keep it as short as the other entries.                              
  Draft the "Corrections" rows. Include:                                        
    - D11: case-sensitive names -> one normalised form, "Spain".                
    - The already-playing test: now checks which team the exception names, and  
  padding on the away side too.                                                 
  - Show me both drafts and wait for my OK.                                     
                                                                                
  Don't push, don't open a PR and don't start step 3.                           

  Called ccd_turn 2 times, ran 1 shell command (ctrl+o to expand)

⏺ Bash(T='`should_keep_returned_summary_unchanged_when_board_changes_later`' &&
      sed -i '' "s/- \[ \] $T/- [x] $T/" docs/QA-checklist.md && git diff -U0
      docs/QA-checkli…)
  ⎿  diff --git a/docs/QA-checklist.md b/docs/QA-checklist.md
     index e672784..44299e8 100644
     --- a/docs/QA-checklist.md
     … +38 lines (ctrl+o to expand)
  ⎿  Updated docs/QA-checklist.md +1 -1
      20    - [x] `should_capitalise_team_names_when_match_started`
      21    - [x] `should_format_match_like_brief_when_converted_to_strin
          g`
      22    - [x] `should_throw_when_caller_modifies_summary`
      23 -  - [ ] `should_keep_returned_summary_unchanged_when_board_chan
         -ges_later`                                                     
      23 +  - [x] `should_keep_returned_summary_unchanged_when_board_chan
         +ges_later`                                                     
      24  - [ ] **3. Update the score**
      25    - [ ] `should_show_new_score_when_score_updated`
      26    - [ ] `should_update_match_when_name_has_different_case_or_pa
          dding`

⏺ The snapshot Green is committed as bc52657, feat(summary): return an immutable
  snapshot, with the test, your List.copyOf change and the checklist tick.
  ./mvnw verify passed first with all 29 tests. The working tree is clean and
  nothing is pushed.

  All 13 tests in step 2 are now ticked. I left the "2. Start a match" heading
  unticked, because you only asked for the test.

  I'm stopping here for your export. Run /export and save it in docs/ai/.
  Following the existing names, it could be
  docs/ai/session-07-start-match-rules.md.

  Tell me when it's there, and I'll show you both AI.md drafts here before
  editing the file:
  - Prompt history: one entry for this session, as short as the others.
  - Corrections: the D11 row and the already-playing test row.

  I won't open a PR or start step 3.