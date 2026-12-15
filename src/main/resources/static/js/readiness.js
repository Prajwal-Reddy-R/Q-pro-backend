async function loadChecks(){

    const response =
    await fetch(
        "http://localhost:8080/tokenreadiness/fetchall"
    );

    const data =
    await response.json();

    let html = `
    <tr>
       <th>ID</th>
       <th>Token ID</th>
       <th>Status</th>
       <th>Guidance</th>
    </tr>`;

    data.forEach(check=>{

        html += `
        <tr>
           <td>${check.id}</td>
           <td>${check.tokenId}</td>
           <td>${check.readinessStatus}</td>
           <td>${check.guidanceText}</td>
        </tr>`;
    });

    document
    .getElementById("readyTable")
    .innerHTML = html;
}

window.onload = loadChecks;