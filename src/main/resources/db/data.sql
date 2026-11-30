INSERT INTO ops_source (id, create_by, create_time, del_flag, source_code, source_name, source_type, base_url, enabled, remark)
VALUES (1, 'system', CURRENT_TIMESTAMP, '0', 'gitcoin_demo', 'Gitcoin Demo Source', 'HTTP', 'https://example.invalid', 1, 'scaffold seed');

INSERT INTO gf_round (id, create_by, create_time, del_flag, round_code, round_name, chain, mechanism, matching_pool, currency, status, source_id, remark)
VALUES (1, 'system', CURRENT_TIMESTAMP, '0', 'GG-DEMO-01', 'Demo Quadratic Round', 'Arbitrum', 'quadratic', 100000, 'USD', 'ACTIVE', 1, 'seed');

INSERT INTO gf_project (id, create_by, create_time, del_flag, project_code, project_name, owner_name, website, github_url, description, status, source_id)
VALUES (1, 'system', CURRENT_TIMESTAMP, '0', 'PROJ-DEMO-01', 'GrantOps Ledger', 'you', 'https://example.invalid', 'https://github.com/example/grantops-ledger', 'Scaffold seed project', 'ACTIVE', 1);
