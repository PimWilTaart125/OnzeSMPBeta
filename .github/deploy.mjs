import { createHash } from 'crypto';
import { readFileSync } from 'fs';
import { resolve } from 'path';
import { Client } from '@modelcontextprotocol/sdk/client/index.js';
import { StreamableHTTPClientTransport } from '@modelcontextprotocol/sdk/client/streamableHttp.js';

const MCP_SERVER_URL = process.env.MCP_SERVER_URL || 'https://mcp.onzesmp.nl/mcp';
const MCP_AUTH_TOKEN = process.env.MCP_AUTH_TOKEN;
const JAR_NAME = process.env.JAR_NAME || 'OnzeSMP.jar';
const JAR_PATH = process.env.JAR_PATH || resolve(`build/libs/${JAR_NAME}`);
const REMOTE_JAR_PATH = process.env.REMOTE_PLUGIN_PATH || `plugins/${JAR_NAME}`;
const BACKUP_DIR = process.env.BACKUP_DIR || 'plugins/OnzeSMPBeta/backups';
const RUN_ID = process.env.GITHUB_RUN_ID || String(Date.now());
const DO_RESTART = (process.env.DO_RESTART || 'true') !== 'false';

if (!MCP_AUTH_TOKEN) {
  console.error('MCP_AUTH_TOKEN not set');
  process.exit(1);
}

function textOf(result) {
  return (result?.content || [])
    .filter((item) => item?.type === 'text')
    .map((item) => item.text)
    .join('\n');
}

async function call(client, name, args) {
  const result = await client.callTool({ name, arguments: args });
  const output = textOf(result);
  if (result.isError) throw new Error(`${name}: ${output}`);
  return output;
}

async function main() {
  // Auth gaat via de Authorization-header, nooit via de URL (geen token in logs/proxies).
  const transport = new StreamableHTTPClientTransport(new URL(MCP_SERVER_URL), {
    requestInit: { headers: { Authorization: `Bearer ${MCP_AUTH_TOKEN}` } },
  });
  const client = new Client({ name: 'github-actions-deploy', version: '2.0.0' }, { capabilities: {} });

  try {
    await client.connect(transport);
    console.log('Connected to MCP server');

    const jar = readFileSync(JAR_PATH);
    const jarBase64 = jar.toString('base64');
    const sha256 = createHash('sha256').update(jar).digest('hex');
    console.log(`JAR: ${jar.length} bytes, sha256 ${sha256}`);

    // 1) Backup van de huidige jar (overschrijft niets, alleen een nieuw bestand).
    const backupPath = `${BACKUP_DIR}/${JAR_NAME.replace(/\.jar$/i, '')}-before-deploy-${RUN_ID}.jar`;
    try {
      const oldBase64 = (await call(client, 'read_file_base64', { path: REMOTE_JAR_PATH })).trim();
      if (oldBase64) {
        Buffer.from(oldBase64, 'base64'); // valideer
        await call(client, 'write_file_base64', { path: backupPath, content: oldBase64 });
        console.log(`Backup: ${backupPath}`);
      }
    } catch (error) {
      console.log(`Geen bestaande jar om te backuppen: ${error.message}`);
    }

    // 2) Upload: direct overschrijven, zonder delete (geen gat waarin de jar ontbreekt).
    await call(client, 'write_file_base64', { path: REMOTE_JAR_PATH, content: jarBase64 });
    console.log(`Uploaded: ${REMOTE_JAR_PATH}`);

    // 3) Verificeer byte-voor-byte.
    const remoteBase64 = (await call(client, 'read_file_base64', { path: REMOTE_JAR_PATH })).trim();
    if (remoteBase64 !== jarBase64) {
      throw new Error('Upload-verificatie mislukt: server-bytes wijken af');
    }
    console.log('Upload byte-voor-byte geverifieerd');

    // 4) Herstart via een eenmalige scheduled task, zodat de Actions-verbinding niet verbroken wordt.
    if (DO_RESTART) {
      const taskId = `gh-deploy-${RUN_ID}`.slice(0, 64);
      const output = await call(client, 'schedule_task', {
        action: 'register',
        id: taskId,
        command: 'restart',
        delay: '30s',
      });
      console.log(`Restart gepland (${taskId}): ${output}`);
    } else {
      console.log('Restart overgeslagen (DO_RESTART=false)');
    }

    console.log('Deploy klaar');
  } catch (error) {
    console.error('Deployment failed:', error);
    process.exit(1);
  } finally {
    await client.close();
    await transport.close();
  }
}

main();
