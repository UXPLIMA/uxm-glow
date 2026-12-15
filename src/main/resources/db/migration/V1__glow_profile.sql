-- One row per player who has chosen a glow. A player who has chosen nothing, or who has turned the glow
-- off, has no row: the default costs no storage and no read.
--
-- mode        SOLID or CYCLE. OFF is never stored, because it is the absence of a row.
-- colours     the chosen colour ids, in order, separated by a comma. One id for SOLID.
-- interval_ms how long one step of a cycle lasts. Zero for SOLID, which has no steps.
CREATE TABLE IF NOT EXISTS {prefix}profile (
    player_id   VARCHAR(36)  NOT NULL,
    mode        VARCHAR(16)  NOT NULL,
    colours     VARCHAR(255) NOT NULL,
    interval_ms BIGINT       NOT NULL,
    PRIMARY KEY (player_id)
);
