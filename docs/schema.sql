-- SQL Schema for LeetQuery Metadata Engine
-- Paste this into the Supabase SQL Editor

-- 1. Scenarios Table (e.g., Student, Hospital, Library)
CREATE TABLE scenarios (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name TEXT NOT NULL,
    description TEXT,
    order_index INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- 2. Scenario Steps (Tutorial Flow: CREATE -> INSERT -> SELECT etc.)
CREATE TABLE scenario_steps (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    scenario_id UUID REFERENCES scenarios(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    instruction TEXT NOT NULL,
    hint TEXT,
    expected_command_type TEXT NOT NULL, -- e.g., 'CREATE', 'INSERT'
    order_index INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- 3. Problems Table (LeetCode Style)
CREATE TABLE problems (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    difficulty TEXT CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    points INT DEFAULT 10,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- 4. User Progress Tracking
CREATE TABLE user_progress (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    scenario_step_id UUID REFERENCES scenario_steps(id),
    problem_id UUID REFERENCES problems(id),
    status TEXT DEFAULT 'completed',
    completed_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    UNIQUE(user_id, scenario_step_id),
    UNIQUE(user_id, problem_id)
);

-- Enable Row Level Security (RLS)
ALTER TABLE scenarios ENABLE ROW LEVEL SECURITY;
ALTER TABLE scenario_steps ENABLE ROW LEVEL SECURITY;
ALTER TABLE problems ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_progress ENABLE ROW LEVEL SECURITY;

-- RLS Policies
-- Everyone can read scenarios, steps, and problems
CREATE POLICY "Allow public read access on scenarios" ON scenarios FOR SELECT USING (true);
CREATE POLICY "Allow public read access on scenario_steps" ON scenario_steps FOR SELECT USING (true);
CREATE POLICY "Allow public read access on problems" ON problems FOR SELECT USING (true);

-- Users can only see and manage their own progress
CREATE POLICY "Users can manage their own progress" 
ON user_progress 
FOR ALL 
USING (auth.uid() = user_id) 
WITH CHECK (auth.uid() = user_id);
