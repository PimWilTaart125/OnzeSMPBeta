import { readFileSync } from 'fs';
import { SSEClientTransport } from '@modelcontextprotocol/sdk/client/sse.js';
import { Client } from '@modelcontextprotocol/sdk/client/index.js';

const MCP_SERVER_URL = process.env.MCP_SERVER_URL || 'https://mcp.onzesmp.nl/mcp';
const MCP_AUTH_TOKEN = process.env.MCP_AUTH_TOKEN;
const JAR_NAME = process.env.JAR_NAME || 'OnzeSMP.jar';
const JAR_PATH = `build/libs/${JAR_NAME}`;
const REMOTE_JAR_PATH = process.env.REMOTE_PLUGIN_PATH || 'plugins/OnzeSMP.jar';

if (!MCP_AUTH_TOKEN) {
  console.error('MCP_AUTH_TOKEN not set');
  process.exit(1);
}

// Add auth token as query parameter (EventSource doesn't support custom headers)
const url = new URL(MCP_SERVER_URL);
url.searchParams.set('authorization', `Bearer ${MCP_AUTH_TOKEN}`);

async function main() {
  const transport = new SSEClientTransport(url);

  const client = new Client(
    { name: 'github-actions-deploy', version: '1.0.0' },
    { capabilities: {} }
  );

  try {
    await client.connect(transport);
    console.log('Connected to MCP server');

    // List available tools
    const tools = await client.listTools();
    console.log('Available tools:', tools.tools.map(t => t.name).join(', '));

    // Read local JAR as base64
    const jarBuffer = readFileSync(JAR_PATH);
    const jarBase64 = jarBuffer.toString('base64');
    console.log(`Read JAR: ${jarBuffer.length} bytes, base64: ${jarBase64.length} chars`);

    // Delete old JAR on server
    console.log('Deleting old JAR...');
    try {
      await client.callTool({
        name: 'delete_file',
        arguments: { path: REMOTE_JAR_PATH },
      });
      console.log('Old JAR deleted');
    } catch (e) {
      console.log('Old JAR not found or already deleted:', e.message);
    }

    // Write new JAR using base64
    console.log('Writing new JAR via base64...');
    await client.callTool({
      name: 'write_file_base64',
      arguments: {
        path: REMOTE_JAR_PATH,
        content: jarBase64,
      },
    });
    console.log('JAR deployed successfully!');
    console.log('NOTE: Server NOT restarted - restart manually when ready.');

  } catch (error) {
    console.error('Deployment failed:', error);
    process.exit(1);
  } finally {
    await client.close();
    await transport.close();
  }
}

main();