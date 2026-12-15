-- WAVI Phase 1 Foundation — Completely New Supabase Backend Schema
-- Privacy-First, Offline-First, UUID Device Identity, Strict RLS

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS public.wavi_profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    username TEXT NOT NULL UNIQUE,
    profile_name TEXT NOT NULL,
    avatar_url TEXT,
    is_discoverable BOOLEAN NOT NULL DEFAULT FALSE,
    role TEXT NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'admin')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.wavi_user_devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.wavi_profiles(id) ON DELETE CASCADE,
    device_uuid UUID NOT NULL,
    device_label TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, device_uuid)
);

CREATE TABLE IF NOT EXISTS public.wavi_security_recovery (
    user_id UUID PRIMARY KEY REFERENCES public.wavi_profiles(id) ON DELETE CASCADE,
    secret_question TEXT NOT NULL,
    secret_answer_hash TEXT NOT NULL,
    recovery_code_hash TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.wavi_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES public.wavi_profiles(id) ON DELETE SET NULL,
    event_type TEXT NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.wavi_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wavi_user_devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wavi_security_recovery ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wavi_audit_logs ENABLE ROW LEVEL SECURITY;

-- Profiles: users read/update only their own profile; discoverable profiles opt-in
CREATE POLICY wavi_profiles_select_own ON public.wavi_profiles
    FOR SELECT USING (auth.uid() = id OR is_discoverable = TRUE);

CREATE POLICY wavi_profiles_update_own ON public.wavi_profiles
    FOR UPDATE USING (auth.uid() = id)
    WITH CHECK (auth.uid() = id AND role = 'user');

-- Devices: strictly isolated to owning user
CREATE POLICY wavi_devices_own ON public.wavi_user_devices
    FOR ALL USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- Recovery: strictly isolated to owning user
CREATE POLICY wavi_recovery_own ON public.wavi_security_recovery
    FOR ALL USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- Audit logs: users can only read their own logs; writes happen server-side
CREATE POLICY wavi_audit_select_own ON public.wavi_audit_logs
    FOR SELECT USING (auth.uid() = user_id);
