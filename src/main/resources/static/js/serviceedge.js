async function loadEdges() {

    const response =
    await fetch(
        "http://localhost:8080/serviceedge/fetchall"
    );

    const data =
    await response.json();

    let html = `
    <tr>
        <th>ID</th>
        <th>Tenant</th>
        <th>From</th>
        <th>To</th>
        <th>Walk Time</th>
        <th>Mandatory</th>
    </tr>`;

    data.forEach(edge => {

        html += `
        <tr>
            <td>${edge.id}</td>
            <td>${edge.tenantId}</td>
            <td>${edge.fromServiceId}</td>
            <td>${edge.toServiceId}</td>
            <td>${edge.transitionWalkMins}</td>
            <td>${edge.isMandatory}</td>
        </tr>`;
    });

    document
    .getElementById("edgeTable")
    .innerHTML = html;
}

window.onload = loadEdges;