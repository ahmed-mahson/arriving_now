-- واصل الآن · Arriving Now
-- مخطط قاعدة البيانات على Supabase (PostgreSQL)
-- المشروع: fndyygmbwutomxxnbjly
-- شغّل هذا الملف من SQL Editor في لوحة Supabase بعد إنشاء المشروع.

create extension if not exists postgis;

-- ---------------------------------------------------------------- الأنواع
do $$ begin
  create type app_role as enum ('customer', 'merchant', 'courier', 'admin');
exception when duplicate_object then null; end $$;

do $$ begin
  create type order_status as enum ('new', 'accepted', 'preparing', 'ready', 'on_way', 'delivered', 'cancelled');
exception when duplicate_object then null; end $$;

do $$ begin
  create type payment_channel as enum ('cash', 'wallet');
exception when duplicate_object then null; end $$;

-- ---------------------------------------------------------------- الملفات الشخصية
create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default '',
  phone text unique,
  role app_role not null default 'customer',
  approved boolean not null default false,
  avatar_url text,
  created_at timestamptz not null default now()
);

-- حساب مدير النظام: أنشئ المستخدم من Authentication ثم شغّل:
-- update public.profiles set role='admin', approved=true, full_name='احمد محسون' where phone='+967771421919';

create table if not exists public.stores (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(id) on delete cascade,
  name text not null,
  description text default '',
  logo_url text,
  cover_url text,
  phone text,
  address text,
  location geography(point, 4326),
  open boolean not null default true,
  hours text,
  created_at timestamptz not null default now()
);

create table if not exists public.menu_items (
  id uuid primary key default gen_random_uuid(),
  store_id uuid not null references public.stores(id) on delete cascade,
  name text not null,
  description text default '',
  price numeric(12,2) not null check (price > 0),
  category text default 'عام',
  image_url text,
  available boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.addresses (
  id uuid primary key default gen_random_uuid(),
  customer_id uuid not null references public.profiles(id) on delete cascade,
  label text not null default 'المنزل',
  details text not null,
  location geography(point, 4326),
  is_default boolean not null default false
);

-- ---------------------------------------------------------------- الطلبات
create table if not exists public.orders (
  id uuid primary key default gen_random_uuid(),
  number serial not null,
  customer_id uuid references public.profiles(id) on delete set null,
  store_id uuid references public.stores(id) on delete set null,
  courier_id uuid references public.profiles(id) on delete set null,
  status order_status not null default 'new',
  payment payment_channel not null default 'cash',
  items_total numeric(12,2) not null default 0,
  delivery_fee numeric(12,2) not null default 0,
  merchant_commission numeric(12,2) not null default 0,
  driver_commission numeric(12,2) not null default 0,
  customer_note text default '',
  address text,
  location geography(point, 4326),
  created_at timestamptz not null default now(),
  settled_at timestamptz
);

create table if not exists public.order_items (
  id uuid primary key default gen_random_uuid(),
  order_id uuid not null references public.orders(id) on delete cascade,
  menu_item_id uuid references public.menu_items(id) on delete set null,
  name text not null,
  price numeric(12,2) not null,
  qty int not null default 1 check (qty > 0)
);

-- ---------------------------------------------------------------- المحافظ والعمولات
create table if not exists public.wallets (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid unique references public.profiles(id) on delete cascade,
  role app_role not null,
  balance numeric(14,2) not null default 0,
  credit_limit numeric(14,2) not null default 0
);

create table if not exists public.ledger_entries (
  id uuid primary key default gen_random_uuid(),
  wallet_id uuid not null references public.wallets(id) on delete cascade,
  order_id uuid references public.orders(id) on delete set null,
  amount numeric(14,2) not null,
  description text not null,
  created_at timestamptz not null default now()
);

create table if not exists public.payment_methods (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid not null references public.profiles(id) on delete cascade,
  provider text not null,
  account_number text not null,
  holder_name text not null,
  is_default boolean not null default false
);

create table if not exists public.commission_settings (
  id int primary key default 1 check (id = 1),
  merchant_rate numeric(5,4) not null default 0.15,
  driver_rate numeric(5,4) not null default 0.20,
  updated_by uuid references public.profiles(id),
  updated_at timestamptz not null default now()
);
insert into public.commission_settings (id) values (1) on conflict do nothing;

-- ---------------------------------------------------------------- التريجرات
create or replace function public.handle_new_user()
returns trigger language plpgsql security definer set search_path = public as $$
begin
  insert into public.profiles (id, full_name, phone, role, approved)
  values (
    new.id,
    coalesce(new.raw_user_meta_data->>'full_name', ''),
    new.phone,
    case
      when new.raw_user_meta_data->>'role' in ('customer', 'merchant', 'courier')
        then (new.raw_user_meta_data->>'role')::app_role
      else 'customer'
    end,
    false
  ) on conflict (id) do nothing;
  return new;
end; $$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created after insert on auth.users
  for each row execute function public.handle_new_user();

create or replace function public.is_admin()
returns boolean language sql stable security definer set search_path = public as $$
  select exists (select 1 from public.profiles where id = auth.uid() and role = 'admin');
$$;

-- ---------------------------------------------------------------- RLS
alter table public.profiles enable row level security;
alter table public.stores enable row level security;
alter table public.menu_items enable row level security;
alter table public.addresses enable row level security;
alter table public.orders enable row level security;
alter table public.order_items enable row level security;
alter table public.wallets enable row level security;
alter table public.ledger_entries enable row level security;
alter table public.payment_methods enable row level security;
alter table public.commission_settings enable row level security;

drop policy if exists "profiles self read" on public.profiles;
create policy "profiles self read" on public.profiles for select using (id = auth.uid() or public.is_admin());
drop policy if exists "profiles self update" on public.profiles;
create policy "profiles self update" on public.profiles for update using (id = auth.uid()) with check (id = auth.uid());
drop policy if exists "profiles admin all" on public.profiles;
create policy "profiles admin all" on public.profiles for all using (public.is_admin()) with check (public.is_admin());

-- منع المستخدم من ترقية نفسه أو تغيير حالة الاعتماد
create or replace function public.protect_profile_fields()
returns trigger language plpgsql security definer set search_path = public as $$
begin
  if not public.is_admin() then
    new.role := old.role;
    new.approved := old.approved;
    new.phone := old.phone;
  end if;
  return new;
end; $$;

drop trigger if exists protect_profile_fields on public.profiles;
create trigger protect_profile_fields before update on public.profiles
  for each row execute function public.protect_profile_fields();

drop policy if exists "stores public read" on public.stores;
create policy "stores public read" on public.stores for select using (true);
drop policy if exists "stores owner write" on public.stores;
create policy "stores owner write" on public.stores for all using (owner_id = auth.uid() or public.is_admin()) with check (owner_id = auth.uid() or public.is_admin());

drop policy if exists "menu public read" on public.menu_items;
create policy "menu public read" on public.menu_items for select using (true);
drop policy if exists "menu owner write" on public.menu_items;
create policy "menu owner write" on public.menu_items for all
  using (exists (select 1 from public.stores s where s.id = store_id and (s.owner_id = auth.uid() or public.is_admin())))
  with check (exists (select 1 from public.stores s where s.id = store_id and (s.owner_id = auth.uid() or public.is_admin())));

drop policy if exists "addresses own" on public.addresses;
create policy "addresses own" on public.addresses for all using (customer_id = auth.uid() or public.is_admin()) with check (customer_id = auth.uid() or public.is_admin());

drop policy if exists "orders parties read" on public.orders;
create policy "orders parties read" on public.orders for select using (
  customer_id = auth.uid() or courier_id = auth.uid()
  or exists (select 1 from public.stores s where s.id = store_id and s.owner_id = auth.uid())
  or public.is_admin()
);
drop policy if exists "orders customer insert" on public.orders;
create policy "orders customer insert" on public.orders for insert with check (customer_id = auth.uid() or public.is_admin());
drop policy if exists "orders parties update" on public.orders;
create policy "orders parties update" on public.orders for update using (
  customer_id = auth.uid() or courier_id = auth.uid()
  or exists (select 1 from public.stores s where s.id = store_id and s.owner_id = auth.uid())
  or public.is_admin()
);

drop policy if exists "order items parties" on public.order_items;
create policy "order items parties" on public.order_items for select using (
  exists (select 1 from public.orders o where o.id = order_id and (
    o.customer_id = auth.uid() or o.courier_id = auth.uid()
    or exists (select 1 from public.stores s where s.id = o.store_id and s.owner_id = auth.uid())
    or public.is_admin()))
);
drop policy if exists "order items insert" on public.order_items;
create policy "order items insert" on public.order_items for insert with check (
  exists (select 1 from public.orders o where o.id = order_id and o.customer_id = auth.uid())
);

drop policy if exists "wallets own read" on public.wallets;
create policy "wallets own read" on public.wallets for select using (profile_id = auth.uid() or public.is_admin());
drop policy if exists "ledger own read" on public.ledger_entries;
create policy "ledger own read" on public.ledger_entries for select using (
  exists (select 1 from public.wallets w where w.id = wallet_id and (w.profile_id = auth.uid() or public.is_admin()))
);
drop policy if exists "payment methods own" on public.payment_methods;
create policy "payment methods own" on public.payment_methods for all using (profile_id = auth.uid() or public.is_admin()) with check (profile_id = auth.uid() or public.is_admin());

drop policy if exists "commission read" on public.commission_settings;
create policy "commission read" on public.commission_settings for select using (true);
drop policy if exists "commission admin write" on public.commission_settings;
create policy "commission admin write" on public.commission_settings for update using (public.is_admin());

-- ---------------------------------------------------------------- لحظي + فهارس
do $$ begin
  if not exists (select 1 from pg_publication_tables where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'orders') then
    alter publication supabase_realtime add table public.orders;
  end if;
  if not exists (select 1 from pg_publication_tables where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'order_items') then
    alter publication supabase_realtime add table public.order_items;
  end if;
end $$;

create index if not exists orders_status_idx on public.orders(status);
create index if not exists orders_store_idx on public.orders(store_id);
create index if not exists orders_courier_idx on public.orders(courier_id);
create index if not exists menu_store_idx on public.menu_items(store_id);
create index if not exists stores_location_idx on public.stores using gist(location);
create index if not exists orders_location_idx on public.orders using gist(location);

-- ---------------------------------------------------------------- ������� ������ �������� ��������
create table if not exists public.system_settings (
  id int primary key default 1 check (id = 1),
  base_delivery_fee numeric not null default 500,
  per_km_fee numeric not null default 200,
  default_driver_commission numeric not null default 80,
  default_store_commission numeric not null default 10
);
insert into public.system_settings (id) values (1) on conflict do nothing;

create table if not exists public.categories (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  icon_url text,
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.banners (
  id uuid primary key default gen_random_uuid(),
  title text,
  image_url text not null,
  target_store_id uuid references public.stores(id) on delete set null,
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.coupons (
  id uuid primary key default gen_random_uuid(),
  code text unique not null,
  discount_type text not null default 'percentage',
  discount_value numeric not null,
  expiry_date timestamptz,
  is_active boolean not null default true
);

create table if not exists public.financial_settlements (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references public.profiles(id) on delete set null,
  amount numeric not null,
  transaction_type text not null,
  notes text,
  admin_id uuid references public.profiles(id) on delete set null,
  created_at timestamptz not null default now()
);

create table if not exists public.assistants (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid references public.profiles(id) on delete cascade,
  permissions text[] not null default '{}',
  created_by uuid references public.profiles(id) on delete set null,
  created_at timestamptz not null default now()
);

alter table public.system_settings enable row level security;
alter table public.categories enable row level security;
alter table public.banners enable row level security;
alter table public.coupons enable row level security;
alter table public.financial_settlements enable row level security;
alter table public.assistants enable row level security;

drop policy if exists "settings public read" on public.system_settings;
create policy "settings public read" on public.system_settings for select using (true);
drop policy if exists "settings admin write" on public.system_settings;
create policy "settings admin write" on public.system_settings for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "categories public read" on public.categories;
create policy "categories public read" on public.categories for select using (true);
drop policy if exists "categories admin write" on public.categories;
create policy "categories admin write" on public.categories for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "banners public read" on public.banners;
create policy "banners public read" on public.banners for select using (true);
drop policy if exists "banners admin write" on public.banners;
create policy "banners admin write" on public.banners for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "coupons public read" on public.coupons;
create policy "coupons public read" on public.coupons for select using (true);
drop policy if exists "coupons admin write" on public.coupons;
create policy "coupons admin write" on public.coupons for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "settlements admin" on public.financial_settlements;
create policy "settlements admin" on public.financial_settlements for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "assistants admin" on public.assistants;
create policy "assistants admin" on public.assistants for all using (public.is_admin()) with check (public.is_admin());

-- ---------------------------------------------------------------- ���� ���� ������
-- ���� ������ Auth ������� (���� 771421919) ���� ���� �����.
-- ���� �������� ����� �� Authentication > Users �� ���� ��� �����.
insert into public.profiles (id, full_name, phone, role, approved)
select u.id, '���� �����', u.phone, 'admin', true
from auth.users u
where u.phone like '%771421919'
on conflict (id) do update
  set role = 'admin', approved = true, full_name = '���� �����';

-- ---------------------------------------------------------------- RLS ����� PostGIS
-- ���� �����: Table public.spatial_ref_sys is public, but RLS has not been enabled.
alter table public.spatial_ref_sys enable row level security;
drop policy if exists "spatial_ref_sys read" on public.spatial_ref_sys;
create policy "spatial_ref_sys read" on public.spatial_ref_sys for select using (true);
