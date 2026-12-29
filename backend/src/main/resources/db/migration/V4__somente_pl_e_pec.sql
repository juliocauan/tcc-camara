DELETE FROM resumo WHERE id_proposicao IN (SELECT id FROM proposicao WHERE tipo NOT IN ('PL', 'PEC'));
DELETE FROM proposicao_acompanhada WHERE id_proposicao IN (SELECT id FROM proposicao WHERE tipo NOT IN ('PL', 'PEC'));
DELETE FROM consulta_proposicao WHERE id_proposicao IN (SELECT id FROM proposicao WHERE tipo NOT IN ('PL', 'PEC'));
DELETE FROM proposicao WHERE tipo NOT IN ('PL', 'PEC');
