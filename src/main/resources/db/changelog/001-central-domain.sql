create schema game;

create table game.games (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    code varchar(255) not null,
    name varchar(255) not null,
    status varchar(255) not null,
    check (status in ('ACTIVE', 'MAINTENANCE', 'RETIRED')),
    unique (code)
);

create table game.game_platforms (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    platform varchar(255) not null,
    enabled boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    check (platform in ('ANDROID', 'IOS', 'WINDOWS', 'MACOS', 'LINUX', 'WEB', 'OTHER')),
    unique (game_id, platform)
);

create table game.game_versions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    platform_id uuid not null,
    version_name varchar(255) not null,
    build_number bigint not null,
    supported boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, platform_id) references game.game_platforms (game_id, id),
    unique (game_id, platform_id, build_number),
    check (build_number>=0)
);

create table game.game_configs (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    revision bigint not null,
    configuration text not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, revision),
    check (revision>0)
);

create table game.feature_flags (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    code varchar(255) not null,
    enabled boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, code)
);

create schema identity;

create table identity.accounts (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    type varchar(255) not null,
    status varchar(255) not null,
    last_login_at timestamp without time zone,
    onboarding_key varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    check (type in ('GUEST', 'REGISTERED')),
    check (status in ('ACTIVE', 'SUSPENDED', 'BANNED', 'CLOSED')),
    unique (game_id, onboarding_key)
);

create table identity.credentials (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    account_id uuid not null,
    provider varchar(255) not null,
    subject varchar(255) not null,
    secret_hash varchar(255),
    verified_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, account_id) references identity.accounts (game_id, id),
    check (provider in ('GUEST', 'EMAIL', 'GOOGLE', 'APPLE')),
    unique (game_id, provider, subject),
    check (provider NOT IN ('EMAIL','GUEST') OR secret_hash IS NOT NULL)
);

create table identity.devices (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    account_id uuid not null,
    installation_id varchar(255) not null,
    push_token text,
    enabled boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, account_id) references identity.accounts (game_id, id),
    unique (game_id, account_id, installation_id),
    unique (game_id, account_id, id)
);

create table identity.sessions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    account_id uuid not null,
    device_id uuid,
    refresh_token_hash varchar(255) not null,
    expires_at timestamp without time zone not null,
    revoked_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, account_id) references identity.accounts (game_id, id),
    unique (game_id, refresh_token_hash),
    foreign key (game_id, account_id, device_id) references identity.devices (game_id, account_id, id)
);

create table identity.account_bans (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    account_id uuid not null,
    reason varchar(255) not null,
    starts_at timestamp without time zone not null,
    ends_at timestamp without time zone,
    revoked_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, account_id) references identity.accounts (game_id, id),
    check (ends_at IS NULL OR ends_at>starts_at)
);

create schema player;

create table player.players (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    account_id uuid not null,
    player_code varchar(255) not null,
    status varchar(255) not null,
    last_played_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, account_id) references identity.accounts (game_id, id),
    check (status in ('ACTIVE', 'ARCHIVED')),
    unique (game_id, account_id),
    unique (game_id, player_code)
);

create table player.player_profiles (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    display_name varchar(255) not null,
    avatar_key varchar(255),
    frame_key varchar(255),
    title varchar(255),
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    unique (game_id, player_id)
);

create table player.player_settings (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    locale varchar(255) not null,
    sound_enabled boolean not null,
    music_enabled boolean not null,
    notifications_enabled boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    unique (game_id, player_id)
);

create table player.player_progress (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    player_level integer not null,
    experience bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    unique (game_id, player_id),
    check (player_level>=0 AND experience>=0)
);

create table player.player_restrictions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    feature varchar(255) not null,
    reason varchar(255) not null,
    starts_at timestamp without time zone not null,
    ends_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    check (ends_at IS NULL OR ends_at>starts_at)
);

create schema catalog;

create table catalog.currency_definitions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    code varchar(255) not null,
    name varchar(255) not null,
    active boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, code)
);

create table catalog.item_categories (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    code varchar(255) not null,
    name varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, code)
);

create table catalog.item_definitions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    category_id uuid,
    code varchar(255) not null,
    title varchar(255) not null,
    ownership varchar(255) not null,
    active boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, category_id) references catalog.item_categories (game_id, id),
    check (ownership in ('STACKABLE', 'UNIQUE')),
    unique (game_id, code)
);

create schema economy;

create table economy.ledger_accounts (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid,
    currency_id uuid not null,
    kind varchar(255) not null,
    account_key varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    foreign key (game_id, currency_id) references catalog.currency_definitions (game_id, id),
    check (kind in ('PLAYER', 'ISSUANCE', 'SINK')),
    unique (game_id, player_id, currency_id),
    unique (game_id, currency_id, account_key),
    unique (game_id, currency_id, id),
    check ((kind='PLAYER')=(player_id IS NOT NULL))
);

create table economy.wallet_balances (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    ledger_account_id uuid not null,
    balance bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, ledger_account_id) references economy.ledger_accounts (game_id, id),
    unique (game_id, ledger_account_id)
);

create table economy.economy_transactions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    operation_id uuid not null,
    reason varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, operation_id)
);

create table economy.economy_entries (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    transaction_id uuid not null,
    line_number integer not null,
    currency_id uuid not null,
    ledger_account_id uuid not null,
    delta bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, transaction_id) references economy.economy_transactions (game_id, id),
    foreign key (game_id, currency_id) references catalog.currency_definitions (game_id, id),
    unique (game_id, transaction_id, line_number),
    check (delta<>0),
    foreign key (game_id, currency_id, ledger_account_id) references economy.ledger_accounts (game_id, currency_id, id)
);

create schema inventory;

create table inventory.item_stacks (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    item_id uuid not null,
    quantity bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    foreign key (game_id, item_id) references catalog.item_definitions (game_id, id),
    unique (game_id, player_id, item_id),
    check (quantity>=0)
);

create table inventory.item_instances (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    item_id uuid not null,
    consumed_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    foreign key (game_id, item_id) references catalog.item_definitions (game_id, id),
    unique (game_id, item_id, id)
);

create table inventory.inventory_transactions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    operation_id uuid not null,
    reason varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, operation_id)
);

create table inventory.inventory_entries (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    transaction_id uuid not null,
    line_number integer not null,
    player_id uuid not null,
    item_id uuid not null,
    instance_id uuid,
    delta bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, transaction_id) references inventory.inventory_transactions (game_id, id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    foreign key (game_id, item_id) references catalog.item_definitions (game_id, id),
    unique (game_id, transaction_id, line_number),
    check (delta<>0 AND (instance_id IS NULL OR delta IN (-1,1))),
    foreign key (game_id, item_id, instance_id) references inventory.item_instances (game_id, item_id, id)
);

create schema reward;

create table reward.reward_definitions (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    code varchar(255) not null,
    revision bigint not null,
    published_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, code, revision),
    check (revision>0)
);

create table reward.reward_lines (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    definition_id uuid not null,
    line_number integer not null,
    kind varchar(255) not null,
    currency_id uuid,
    item_id uuid,
    quantity bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, definition_id) references reward.reward_definitions (game_id, id),
    check (kind in ('CURRENCY', 'ITEM', 'XP')),
    foreign key (game_id, currency_id) references catalog.currency_definitions (game_id, id),
    foreign key (game_id, item_id) references catalog.item_definitions (game_id, id),
    unique (game_id, definition_id, line_number),
    check (quantity>0 AND (kind='CURRENCY')=(currency_id IS NOT NULL) AND (kind='ITEM')=(item_id IS NOT NULL))
);

create table reward.reward_grants (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    definition_id uuid not null,
    player_id uuid not null,
    source_type varchar(255) not null,
    source_id varchar(255) not null,
    expires_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, definition_id) references reward.reward_definitions (game_id, id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    unique (game_id, player_id, source_type, source_id),
    unique (game_id, player_id, id)
);

create table reward.reward_claims (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    grant_id uuid not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, grant_id) references reward.reward_grants (game_id, id),
    unique (game_id, grant_id)
);

create schema shop;

create table shop.shops (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    code varchar(255) not null,
    name varchar(255) not null,
    enabled boolean not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, code)
);

create table shop.offers (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    shop_id uuid not null,
    reward_definition_id uuid not null,
    code varchar(255) not null,
    enabled boolean not null,
    starts_at timestamp without time zone,
    ends_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, shop_id) references shop.shops (game_id, id),
    foreign key (game_id, reward_definition_id) references reward.reward_definitions (game_id, id),
    unique (game_id, shop_id, code),
    unique (game_id, id, reward_definition_id),
    check (starts_at IS NULL OR ends_at IS NULL OR ends_at>starts_at)
);

create table shop.offer_prices (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    offer_id uuid not null,
    price_type varchar(255) not null,
    currency_id uuid,
    currency_code varchar(255),
    amount bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, offer_id) references shop.offers (game_id, id),
    check (price_type in ('FREE', 'VIRTUAL', 'REAL')),
    foreign key (game_id, currency_id) references catalog.currency_definitions (game_id, id),
    unique (game_id, offer_id, id),
    check ((price_type='VIRTUAL')=(currency_id IS NOT NULL) AND (price_type='REAL')=(currency_code IS NOT NULL) AND ((price_type='FREE' AND amount=0) OR (price_type<>'FREE' AND amount>0)))
);

create schema commerce;

create table commerce.purchases (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    player_id uuid not null,
    offer_id uuid not null,
    price_id uuid not null,
    reward_definition_id uuid not null,
    grant_id uuid,
    request_key varchar(255) not null,
    status varchar(255) not null,
    price_type varchar(255) not null,
    currency_id uuid,
    currency_code varchar(255),
    amount bigint not null,
    fulfilled_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, player_id) references player.players (game_id, id),
    foreign key (game_id, offer_id) references shop.offers (game_id, id),
    foreign key (game_id, reward_definition_id) references reward.reward_definitions (game_id, id),
    check (status in ('PENDING', 'PAID', 'FULFILLED', 'CANCELLED', 'REFUNDED')),
    check (price_type in ('FREE', 'VIRTUAL', 'REAL')),
    foreign key (game_id, currency_id) references catalog.currency_definitions (game_id, id),
    unique (game_id, player_id, request_key),
    unique (game_id, grant_id),
    foreign key (game_id, offer_id, price_id) references shop.offer_prices (game_id, offer_id, id),
    foreign key (game_id, offer_id, reward_definition_id) references shop.offers (game_id, id, reward_definition_id),
    foreign key (game_id, player_id, grant_id) references reward.reward_grants (game_id, player_id, id),
    check ((price_type='VIRTUAL')=(currency_id IS NOT NULL) AND (price_type='REAL')=(currency_code IS NOT NULL) AND ((price_type='FREE' AND amount=0) OR (price_type<>'FREE' AND amount>0)))
);

create table commerce.purchase_rewards (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    purchase_id uuid not null,
    line_number integer not null,
    kind varchar(255) not null,
    currency_id uuid,
    item_id uuid,
    quantity bigint not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, purchase_id) references commerce.purchases (game_id, id),
    check (kind in ('CURRENCY', 'ITEM', 'XP')),
    foreign key (game_id, currency_id) references catalog.currency_definitions (game_id, id),
    foreign key (game_id, item_id) references catalog.item_definitions (game_id, id),
    unique (game_id, purchase_id, line_number),
    check (quantity>0 AND (kind='CURRENCY')=(currency_id IS NOT NULL) AND (kind='ITEM')=(item_id IS NOT NULL))
);

create schema payment;

create table payment.payments (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    purchase_id uuid not null,
    amount_minor bigint not null,
    currency_code varchar(255) not null,
    status varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, purchase_id) references commerce.purchases (game_id, id),
    check (status in ('PENDING', 'CAPTURED', 'FAILED', 'REFUNDED', 'PARTIALLY_REFUNDED')),
    unique (game_id, purchase_id),
    check (amount_minor>0)
);

create table payment.payment_attempts (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    payment_id uuid not null,
    provider varchar(255) not null,
    merchant_id varchar(255) not null,
    provider_reference varchar(255),
    status varchar(255) not null,
    captured_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, payment_id) references payment.payments (game_id, id),
    check (status in ('PENDING', 'CAPTURED', 'FAILED')),
    unique (provider, merchant_id, provider_reference)
);

create table payment.refunds (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    attempt_id uuid not null,
    request_key varchar(255) not null,
    amount_minor bigint not null,
    status varchar(255) not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, attempt_id) references payment.payment_attempts (game_id, id),
    check (status in ('PENDING', 'SUCCEEDED', 'FAILED')),
    unique (game_id, attempt_id, request_key),
    check (amount_minor>0)
);

create schema notification;

create table notification.notification_templates (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    code varchar(255) not null,
    locale varchar(255) not null,
    body text not null,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    unique (game_id, code, locale)
);

create table notification.notifications (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    account_id uuid not null,
    template_id uuid not null,
    device_id uuid,
    channel varchar(255) not null,
    destination_key varchar(255) not null,
    event_key varchar(255) not null,
    status varchar(255) not null,
    scheduled_at timestamp without time zone not null,
    sent_at timestamp without time zone,
    delivered_at timestamp without time zone,
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, account_id) references identity.accounts (game_id, id),
    foreign key (game_id, template_id) references notification.notification_templates (game_id, id),
    check (channel in ('EMAIL', 'FIREBASE', 'SMS')),
    check (status in ('QUEUED', 'SENT', 'DELIVERED', 'FAILED')),
    unique (game_id, account_id, event_key, channel, destination_key),
    foreign key (game_id, account_id, device_id) references identity.devices (game_id, account_id, id)
);

create table notification.delivery_attempts (
    id uuid primary key,
    created_at timestamp without time zone not null,
    version bigint not null,
    game_id uuid not null,
    notification_id uuid not null,
    attempt_number integer not null,
    status varchar(255) not null,
    provider_reference varchar(255),
    error_code varchar(255),
    unique (game_id, id),
    foreign key (game_id) references game.games (id),
    foreign key (game_id, notification_id) references notification.notifications (game_id, id),
    check (status in ('PENDING', 'SENT', 'FAILED')),
    unique (game_id, notification_id, attempt_number)
);

create schema audit;

create table audit.audit_entries (
    id uuid primary key,
    created_at timestamp without time zone not null,
    game_id uuid not null,
    actor_id uuid,
    action varchar(255) not null,
    target_type varchar(255) not null,
    target_id uuid not null,
    correlation_id uuid not null,
    details text,
    unique (game_id, id),
    foreign key (game_id) references game.games (id)
);

create index ix_sessions_owner on identity.sessions (game_id, account_id);
create index ix_bans_owner on identity.account_bans (game_id, account_id);
create index ix_restrictions_owner on player.player_restrictions (game_id, player_id);
create index ix_ledger_history on economy.economy_entries (game_id, ledger_account_id, created_at);
create index ix_owned_instances on inventory.item_instances (game_id, player_id, item_id);
create index ix_inventory_history on inventory.inventory_entries (game_id, player_id, created_at);
create index ix_payment_attempts on payment.payment_attempts (game_id, payment_id);
create index ix_notification_queue on notification.notifications (game_id, status, scheduled_at);
create index ix_audit_target on audit.audit_entries (game_id, target_type, target_id, created_at);

-- Spring Modulith owns these timestamps and maps them as absolute times.
create table event_publication (
    id uuid primary key,
    publication_date timestamp without time zone not null,
    listener_id varchar(255) not null,
    serialized_event text not null,
    event_type varchar(255) not null,
    completion_date timestamp with time zone,
    last_resubmission_date timestamp with time zone,
    completion_attempts integer not null,
    status varchar(255)
);
