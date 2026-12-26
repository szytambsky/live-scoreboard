# QA checklist

Tracks progress and acceptance checks for `docs/plan.md`.

## Roadmap

- [x] **0. Bootstrap**: Maven Wrapper, `pom.xml`, CI on JDK 25 using GitHub Actions, one smoke test
- [x] **1. Summary**
  - [x] `should_return_empty_summary_when_no_match_started`
- [x] **2. Start a match**
  - [x] `should_list_match_at_0_0_when_match_started`
  - [x] `should_strip_whitespace_when_team_name_is_padded`
  - [x] `should_throw_illegal_argument_when_starting_with_null_team_name`
  - [x] `should_throw_illegal_argument_when_starting_with_blank_team_name`
  - [x] `should_throw_illegal_argument_when_starting_with_same_team_on_both_sides`
  - [x] `should_throw_team_already_playing_when_either_team_is_in_progress`
  - [x] `should_throw_team_already_playing_when_name_case_differs`
  - [x] `should_throw_illegal_argument_when_team_names_differ_only_in_case`
  - [x] `should_collapse_spaces_when_team_name_has_extra_spaces_inside`
  - [x] `should_capitalise_team_names_when_match_started`
  - [x] `should_format_match_like_brief_when_converted_to_string`
  - [x] `should_throw_when_caller_modifies_summary`
  - [x] `should_keep_returned_summary_unchanged_when_board_changes_later`
- [x] **3. Update the score**
  - [x] `should_show_new_score_when_score_updated`
  - [x] `should_update_match_when_name_has_different_case_or_padding`
  - [x] `should_throw_illegal_argument_when_score_is_negative`
  - [x] `should_throw_illegal_argument_when_updating_with_null_team_name`
  - [x] `should_throw_illegal_argument_when_updating_with_blank_team_name`
  - [x] `should_throw_illegal_argument_when_updating_with_same_team_on_both_sides`
  - [x] `should_accept_update_when_score_decreases`
  - [x] `should_leave_match_unchanged_when_score_is_the_same`
  - [x] `should_throw_match_not_found_when_updating_unknown_match`
  - [x] `should_throw_match_not_found_when_team_order_is_swapped`
  - [x] `should_update_only_that_match_when_it_was_not_started_first`
  - [x] `should_show_normalised_names_when_match_not_found`
- [x] **4. Finish a match**
  - [x] `should_remove_match_when_finished`
  - [x] `should_finish_match_when_name_has_different_case_or_padding`
  - [x] `should_throw_illegal_argument_when_finishing_with_null_team_name`
  - [x] `should_throw_illegal_argument_when_finishing_with_blank_team_name`
  - [x] `should_throw_illegal_argument_when_finishing_with_same_team_on_both_sides`
  - [x] `should_throw_match_not_found_when_finishing_unknown_match`
  - [x] `should_throw_match_not_found_when_finishing_with_swapped_team_order`
  - [x] `should_allow_rematch_when_previous_match_finished`
- [x] **5. Ordering by total score**
  - [x] `should_order_by_total_score_when_totals_differ`
- [x] **6. Tie-break**
  - [x] `should_put_latest_started_first_when_totals_equal`
  - [x] `should_rank_rematch_as_latest_when_totals_equal`
  - [x] `should_keep_start_order_when_scores_are_updated_in_different_order`
- [x] **7. Acceptance**: the five-match scenario from section 2 of the plan
  - [x] `should_order_summary_like_brief_when_five_matches_played`
- [x] **8. Snapshot immutability**: both tests moved to the end of step 2
- [x] **9. Concurrency**
  - [x] `should_keep_all_updates_consistent_when_called_from_many_threads`
- [x] **10. Fifth operation: score a goal (D24)**
  - [x] `should_add_goal_to_home_team_when_home_scores`
  - [x] `should_add_goal_to_away_team_when_away_scores`
  - [x] `should_throw_when_scoring_in_unknown_match`
  - [x] `should_count_every_goal_when_scored_from_many_threads`
  - [x] `should_throw_when_side_is_null`
- [x] **11. Refactor pass**: update `README.md`, `AI.md` and `docs/QA-checklist.md`
  - [x] `should_start_only_one_match_when_many_threads_start_with_same_team`
- [x] **12. After v1.0.0: domain types, team names and concurrency**
  - [x] `should_normalise_name_when_team_created`
  - [x] `should_throw_illegal_argument_when_name_is_null`
  - [x] `should_throw_illegal_argument_when_name_is_blank`
  - [x] `should_identify_teams_by_normalised_name_when_created_from_names`
  - [x] `should_throw_illegal_argument_when_both_teams_are_the_same`
  - [x] `should_involve_only_its_own_teams_when_asked`
  - [x] `should_write_only_whole_acronyms_in_capitals_when_team_created`
  - [x] `should_keep_and_in_lower_case_when_it_joins_two_words`
  - [x] `should_treat_non_breaking_space_as_a_space_when_team_created`
  - [x] `should_throw_illegal_argument_when_name_is_only_non_breaking_spaces`
  - [x] `should_return_consistent_summaries_when_matches_start_change_and_finish`
  - [x] `should_finish_match_only_once_when_many_threads_finish_it`
  - [x] `should_not_bring_match_back_when_it_is_updated_while_finishing`
  - [x] `should_keep_summary_correct_after_every_step_when_matches_run_at_the_same_time`

## Definition of Done

- [x] `./mvnw verify` is green
- [x] JaCoCo thresholds from D3 are met
- [x] The acceptance scenario passes
- [x] `README.md` has Assumptions, Reasoning and Trade-offs made; `AI.md` is complete
- [x] The fifth operation is in its own `feat` commit
- [x] No TODOs remain

## Before submission

- [x] All Definition of Done items are checked
- [x] CI is green on `main`
- [x] Licence and repository visibility confirmed with the recruiter
