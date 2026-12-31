-- Indexes on the foreign keys and sort columns used by the queries: PostgreSQL doesn't index foreign keys by itself

-- Dashboard
CREATE INDEX IF NOT EXISTS idx_tab_user_id_tab_order ON public.tab (user_id, tab_order);
CREATE INDEX IF NOT EXISTS idx_widget_tab_id_widget_order ON public.widget (tab_id, widget_order);
CREATE INDEX IF NOT EXISTS idx_mini_widget_user_id ON public.mini_widget (user_id);
CREATE INDEX IF NOT EXISTS idx_notification_notification_date ON public.notification (notification_date);

-- Incident widget
CREATE INDEX IF NOT EXISTS idx_incident_widget_id ON public.incident (widget_id);
CREATE INDEX IF NOT EXISTS idx_incident_streak_incident_id ON public.incident_streak (incident_id);

-- Twitter widget
CREATE INDEX IF NOT EXISTS idx_followed_user_user_id ON public.followed_user (user_id);

-- Workout widget
CREATE INDEX IF NOT EXISTS idx_workout_type_user_id ON public.workout_type (user_id);
CREATE INDEX IF NOT EXISTS idx_workout_session_user_id_workout_date ON public.workout_session (user_id, workout_date);
CREATE INDEX IF NOT EXISTS idx_workout_exercise_session_id_type_id
    ON public.workout_exercise (workout_session_id, workout_type_id);

-- CashManager
CREATE INDEX IF NOT EXISTS idx_label_user_id ON public.label (user_id);
CREATE INDEX IF NOT EXISTS idx_expense_label_id_expense_date ON public.expense (label_id, expense_date);
