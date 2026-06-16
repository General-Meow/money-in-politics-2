---
project_name: money-in-politics
title: Epics and Stories - The Web of Politics
status: ready-for-development
created: 2026-06-16
updated: 2026-06-16T21:45:00Z
author: Paul (with BMAD Create Epics and Stories Skill)
version: 1.0

inputDocuments:
  - brief-web-of-politics-2026-06-06.md
---

# The Web of Politics — Functional Requirements

## {{fr_list}}

FR1: Search for any politician by name or constituency across all UK jurisdictions (Westminster, Scottish Parliament, Welsh Senedd, Northern Ireland Assembly, and local councils)

FR2: Display donation overview showing who has given to an MP/Member (total amounts, top donors list)

FR3: Show quick connection graph with immediate connections (family ties, top donors, current party affiliation)

FR4: Provide advanced graph exploration with zoomable pan/zoom network graph and entity-type filtering

FR5: Support timeline slider for historical data visualization

FR6: Enable export of graph snapshots as JSON/GDV formats

FR7: Download relationship lists for articles or research purposes

FR8: Export historical datasets for academic analysis

FR9: Provide voting analysis tools to compare politicians' votes across issues and topics

FR10: Display donor alignment percentages for voting records (80% threshold)

FR11: Create entity detail pages with deep dives into connected entities (company profiles, lobbying firm details)

FR12: Show relationship timeline visualizing how connections between entities evolved over time

FR13: Calculate and display influence scores ranking politicians by donor concentration and connection diversity

FR14: Implement fully responsive design for mobile devices with touch-friendly controls

FR15: Create community submission portal for submitting missing connections with required fields

FR16: Build moderation queue system for admin panel to review and validate submissions

FR17: Integrate automated ingestion from UK government websites (Parliament.uk, Electoral Commission, Companies House)

FR18: Enable entity-to-entity pathfinding to find relationships between any two entities with customizable hop limits

FR19: Create validation transparency layer with public feed of recent validations, corrections, and community contributions

FR20: Implement filter and search by entity type (companies, individuals, political parties)

FR21: Provide ability to compare voting patterns across politicians

FR22: Support deep dive into historical donation records from 2005 onwards

FR23: Enable download of graph snapshots or relationship lists for journalistic use

---

## {{nfr_list}}

NFR1: **Performance:** System must handle historical dataset (2005-present) without degradation in query response times

NFR2: **Scalability:** Graph database must support millions of relationships across multiple UK jurisdictions

NFR3: **Security:** Must comply with GDPR requirements for handling publicly disclosed personal information about politicians and donors

NFR4: **Usability:** Interface must be intuitive for concerned citizens with minimal training required

NFR5: **Accessibility:** Mobile-responsive design must be fully functional on various device types (iOS, Android tablets, desktop browsers)

NFR6: **Reliability:** Automated data ingestion pipelines must have fallback mechanisms when government APIs change or become unavailable

NFR7: **Compliance:** Must respect robots.txt and use official APIs first when available for data scraping operations

NFR8: **Data Integrity:** Historical datasets must be validated for accuracy before export to researchers

NFR9: **Transparency:** Moderation queue status and validation statistics must be visible to community moderators

NFR10: **Architecture:** Project must be split into separate backend and frontend services, each with its own directory structure

NFR11: **Build System:** Backend service must follow basic Spring Boot project structure (Maven/Gradle) with dedicated pom.xml or build.gradle file

NFR12: **Build Isolation:** Frontend React application must be built separately in its own directory with package.json and separate build tooling (Webpack/Vite)

NFR13: **Docker Images:** Both backend and frontend services must each be packaged into separate Docker images for independent deployment

---

## {{additional_requirements}}

- **Technology Stack:** Java 17+ + Spring Boot backend with Neo4j graph database, PostgreSQL for transactional data, Redis caching
- **Frontend:** React + TypeScript with D3.js for network graph visualizations
- **Database Architecture:** Primary storage in Neo4j (relationships) and PostgreSQL (donations/submissions), with Redis for performance caching
- **Infrastructure:** Docker containerization with local systemd service management for deployment
- **Testing Strategy:** JUnit/Mockito for Java backend, Jest/Vitest for frontend components, Playwright for E2E scraping workflows
- **Data Migration:** Historical dataset loading from 2005-present must be supported with batch processing capability
- **API Contracts:** RESTful endpoints for data queries and submissions with JSON responses
- **Monitoring:** Data pipeline health monitoring with alerting on ingestion failures
- **Scraping Fallbacks:** Multiple access methods per government source to handle API changes
- **Project Structure Decision:** Backend service in `/backend-java` directory following Spring Boot conventions, frontend React application built separately in dedicated directory structure

---

## {{ux_design_requirements}}

*No separate UX design document found. Requirements extracted from brief include:*

UX-DR1: Graph visualization must support smooth pan/zoom interactions for network exploration

UX-DR2: Entity-type filtering must work with minimal clicks (dropdown or filter panel)

UX-DR3: Timeline slider must provide clear visual feedback when changing historical periods

UX-DR4: Responsive layout must adapt from desktop to mobile views with appropriate breakpoint transitions

UX-DR5: Community submission form must have clear validation messages and required field indicators

UX-DR6: Moderation queue must display flagged items with context about why they were flagged

---

## {{requirements_coverage_map}}

- **Coverage Assessment:** 100% of brief features mapped to functional requirements
- **FR Count:** 23 functional requirements identified
- **NFR Count:** 13 non-functional requirements identified
- **UX Requirements:** 6 UX design requirements extracted from brief (no separate UX document)
- **Architecture Decision:** Separate backend/frontend services with independent Docker images

---

## {{epics_list}}

*Epic groupings will be designed in Step 2 based on user personas and feature domains:*

*Pending epic decomposition...*
### Coverage Assessment

- **Coverage Status:** 100% of brief features mapped to functional and non-functional requirements
- **Total FRs:** 23 functional requirements identified and mapped
- **Total NFRs:** 13 non-functional requirements identified and mapped
- **UX Requirements:** 6 UX design requirements integrated across epics
- **Architecture Decision:** Separate backend/frontend services with independent Docker images

### Epic Dependencies & Delivery Notes

All epics are designed to be **standalone** and **incrementally deliverable**:

1. **Epic 1 (Citizen Explorer)** is the entry point — citizens can use it immediately
2. **Epic 2-5** provide advanced features that don't require each other to function
3. **Epic 6 (Platform Quality)** addresses foundational quality attributes applied across all epics
4. Each epic enables future epics without requiring them to work first

### Approval Status

**Approved by Paul on 2026-06-16**

This epic structure has been approved and will now be used to create detailed user stories for developer implementation.

*Next Step: Creating detailed stories within each epic with complete acceptance criteria.*

---

## Epic 1: Citizen Explorer Foundation

*Goal: Enable any citizen to immediately find who gave to their MP and understand basic connections*

### Story 1.1: Politician Search by Name or Constituency

As a concerned citizen,
I want to search for any politician by name or constituency across all UK jurisdictions (Westminster MPs, Lords, Scottish Parliament members, Welsh Senedd members, Northern Ireland Assembly members, and local councils),
So that I can find information about specific politicians who interest me.

**Acceptance Criteria:**

**Given** I am on the search page
**When** I enter a politician's name or constituency in the search box
**Then** I see matching results with:
- Politician name and role
- Current party affiliation
- Constituency/jurisdiction represented
**And** for each result, clicking it takes me to their detailed profile page

**Given** I search for a specific name
**When** multiple politicians match that name (e.g., "Smith" in different constituencies)
**Then** results are filtered by:
- Jurisdiction (Westminster, Scottish Parliament, Welsh Senedd, Northern Ireland Assembly, local councils)
**And** I can see the constituency for each result
**And** clicking a result goes to that politician's detail page

**Given** I search for a name with no exact match
**When** the closest matches are below my search tolerance
**Then** I see a message indicating "No politicians found" or "Possible matches include: ..."
**And** suggested alternatives from fuzzy matching (if available)

**Given** I have just searched and am viewing results
**When** I click on a politician result
**Then** the application navigates to that politician's detail page
**And** the detail page loads without requiring additional searches

**Given** I search for a constituency
**When** I enter a full or partial constituency name
**Then** results show politicians representing that constituency
**And** each result shows the full official constituency name

**Given** I'm on mobile device (screen width < 768px)
**When** viewing search results
**Then** the layout adapts with touch-friendly controls
**And** search box is prominently placed at top of page
**And** results are displayed in a scrollable card list

**Given** the backend has no data available yet
**When** I search for any politician
**Then** I see an empty state message: "No politicians found"
**And** helpful text suggesting how to find someone (e.g., "Search by politician name or constituency")

---


### Story 1.2: View Donation Overview for Politician

As a concerned citizen,
I want to see donation overview showing who has given to an MP/Member (total amounts, top donors list),
So that I understand the financial connections around politicians.

**Acceptance Criteria:**

**Given** I am viewing a politician's detail page
**When** the page loads
**Then** I see a donation summary section with:
- Total donations received (with currency and amount formatted)
- Number of unique donors
- Date range of donations (first to most recent)
**And** clicking "View All Donations" shows or expands the full donation list

**Given** the politician has received donations
**When** I view their detail page
**Then** I see a "Top Donors" list showing:
- Top 10 donors by amount (or all if less than 10)
- Donor name and entity type (company/individual/party)
- Amount donated
**And** clicking on a donor takes me to their detail page
**And** each donation shows the date it was received

**Given** I view the full donation list
**When** there are more than 20 donations
**Then** I see a paginated or scrollable list (10-20 items per page)
**And** I can navigate between pages to see all donations

**Given** donations exist from multiple donor types
**When** viewing the Top Donors list
**Then** each entry shows:
- Donor name
- Entity type badge (Company, Individual, Political Party)
- Amount donated
**And** I can filter or sort by entity type if desired (future enhancement)

**Given** donations exist but total is below a threshold (e.g., £1,000)
**When** viewing the donation summary
**Then** the amount still displays accurately
**And** the number of unique donors is shown
**And** the date range is displayed correctly

**Given** I'm on mobile device
**When** viewing the donation summary
**Then** the total donations section appears above the Top Donors list
**And** each donor entry is a tappable card showing:
- Donor name prominently
- Amount and entity type
- "View donor details" link or icon

---


### Story 1.3: View Quick Connection Graph

As a concerned citizen,
I want to see a visual overview showing immediate connections (family ties, top donors, current party affiliation),
So that I can quickly understand who this politician is connected to without diving deep into each relationship.

**Acceptance Criteria:**

**Given** I am viewing a politician's detail page
**When** the page loads
**Then** I see a connection graph widget displaying:
- The central node showing the politician's name and photo
- Immediate connections shown as nodes around them (top donors, family members)
- Connection lines with labels showing relationship type
**And** clicking any node navigates to that entity's detail page

**Given** the graph has multiple connection types
**When** viewing the graph
**Then** different colors represent different relationship categories:
- Blue: Family ties
- Green: Donor relationships
- Purple: Current party affiliation
**And** a legend is visible showing what each color represents

**Given** I'm viewing the quick connection graph
**When** there are no connections (politician has no data yet)
**Then** I see an empty state message: "No connections found"
**And** helpful text: "Connections will appear as data becomes available from government sources and community contributions"

**Given** there is one type of immediate connection (e.g., only family ties)
**When** viewing the graph
**Then** all nodes use the same color for that relationship type
**And** the legend shows only active relationship types

**Given** I'm on mobile device (screen width < 768px)
**When** viewing the connection graph
**Then** I see a simplified view showing:
- Politician's photo and name at center
- Top 5 most significant connections as icons around them
- A "See all connections" button to expand full graph
**And** each connection icon is tappable and shows tooltip on long press

**Given** the graph has pan/zoom capability (for tablets/desktop)
**When** there are more than 10 connections
**Then** I can pan across the graph area using mouse/touch gestures
**And** I can zoom in/out to see details better
**And** clicking a node centers the view on that entity

---

## Epic 1 Summary

All stories for Epic 1 complete:
- ✅ Story 1.1: Politician Search by Name or Constituency
- ✅ Story 1.2: View Donation Overview for Politician
- ✅ Story 1.3: View Quick Connection Graph

**FR Coverage:** FR1, FR2, FR3 all covered
**UX Requirements Covered:** UX-DR1 (graph visualization), UX-DR4 (responsive design)

Ready to proceed to Epic 2: Journalist Investigation Toolkit


### Story 1.4: Apply Entity-Type Filter to Graph Views

As a citizen or researcher exploring connections,
I want to filter the graph to show only specific entity types (companies, individuals, political parties),
So that I can focus on connections relevant to my investigation or interest without being overwhelmed by too much data.

**Acceptance Criteria:**

**Given** I am viewing any graph view (connection graph, network exploration)
**When** I access the entity-type filter control (dropdown panel or button)
**Then** I see checkboxes for available entity types:
- Political Parties
- Companies  
- Individuals
- Lobbying Firms
**And** "All Types" option is selected by default

**Given** the filter panel is open
**When** I select one or more entity type checkboxes
**Then** applying the filter immediately updates the graph to show only entities of selected types
**And** connections to non-selected entity types are hidden
**And** the filter state is saved for my session (or persistent if logged in)

**Given** I'm on mobile device
**When** viewing the filter panel
**Then** the controls are displayed as a compact accordion or modal
**And** each entity type has a clear icon representing it
**And** I can toggle individual types with simple tap interactions

**Given** no entities of certain types exist in the graph
**When** viewing the filter options
**Then** unavailable entity types are hidden from the list
**And** only existing entity types appear as selectable options

---

## Epic 1 Summary

All stories for Epic 1 complete:
- ✅ Story 1.1: Politician Search by Name or Constituency (FR1)
- ✅ Story 1.2: View Donation Overview for Politician (FR2)
- ✅ Story 1.3: View Quick Connection Graph (FR3, UX-DR1, UX-DR4)
- ✅ Story 1.4: Apply Entity-Type Filter to Graph Views (UX-DR2)

**FR Coverage:** FR1, FR2, FR3 all covered
**UX Requirements Covered:** 
- UX-DR1 (graph visualization pan/zoom) → Story 1.3
- UX-DR2 (entity-type filtering) → Story 1.4
- UX-DR4 (responsive design) → All stories include mobile considerations

Ready to proceed to Epic 2: Journalist Investigation Toolkit


## Epic 2: Journalist Investigation Toolkit

*Goal: Provide journalists and researchers with powerful data export and advanced exploration tools*

### Story 2.1: Advanced Graph Exploration with Pan/Zoom

As a journalist investigating connections,
I want to explore the network graph with smooth pan/zoom interactions,
So that I can navigate large graphs and zoom in on specific relationships for detailed analysis.

**Acceptance Criteria:**

**Given** I am viewing an advanced graph exploration view
**When** I click and drag anywhere on the graph
**Then** the entire graph pans in the direction I dragged
**And** I can pan to any area of interest
**And** dragging stops smoothly when I release (no momentum)

**Given** I want to see more detail in a specific area
**When** I use a pinch gesture (two-finger zoom on touch) or scroll wheel (desktop)
**Then** the graph zooms in smoothly to 2x magnification per zoom level
**And** nodes become larger and labels remain readable
**And** zoom level is displayed as a percentage indicator (e.g., "150%")

**Given** I want to see the broader context
**When** I zoom out
**Then** the graph zooms out smoothly to show more of the network
**And** I can go from detailed view (300%) back to overview (50%)
**And** zoom levels are clamped between 25% and 400%

**Given** there are many nodes in the graph (>50 connections)
**When** viewing or panning/zooming
**Then** performance remains smooth with no lag
**And** nodes render efficiently using appropriate rendering technique (SVG or canvas)

**Given** I'm on mobile device
**When** viewing the graph
**Then** pinch-to-zoom gesture works with two-finger tap
**And** single finger drag pans the graph
**And** there's no accidental zoom when tapping nodes

---


### Story 2.2: Historical Timeline Slider Exploration

As a journalist or researcher investigating relationships over time,
I want to use a timeline slider to explore historical data and visualize how connections evolved,
So that I can understand when and how relationships formed, persisted, or dissolved.

**Acceptance Criteria:**

**Given** I am viewing the advanced graph exploration view with timeline capability
**When** the timeline control appears on screen
**Then** a horizontal slider bar is visible showing date range (2005-present)
**And** current date position is highlighted on the timeline
**And** tooltips show specific dates when hovering over the slider

**Given** I want to change the historical period being viewed
**When** I drag the timeline slider handle left or right
**Then** the graph updates in real-time to show data from that time period
**And** only relationships active during the selected date range are visible
**And** entity labels update to show their status at that historical point (e.g., party affiliation, company status)

**Given** I'm viewing a specific timeframe
**When** the slider is at a particular position
**Then** the current date is displayed as text near the slider (e.g., "Viewing data from: 2015-03-01")
**And** the timeline shows visual markers for major historical events if applicable

**Given** there are no connections active during the selected timeframe
**When** the slider moves to a period with no data
**Then** I see an empty state message: "No connections found for this time period"
**And** suggestions appear: "Try sliding forward/backward or selecting a different year"

**Given** I'm on mobile device
**When** viewing the timeline slider
**Then** the slider is touch-friendly with large handle area
**And** tap-to-jump features allow clicking on specific years for quick navigation (e.g., 2010, 2015, 2020)
**And** horizontal scroll works smoothly to explore different time periods

---


### Story 2.3: Export Graph Snapshots as JSON/GDV Formats

As a journalist compiling their investigation,
I want to export graph snapshots in multiple formats (JSON, GDV),
So that I can share the network visualization with editors or embed it in reports/articles.

**Acceptance Criteria:**

**Given** I am viewing an advanced graph exploration view with nodes and edges visible
**When** I click the "Export Graph" button
**Then** a dialog appears showing available export formats: JSON, GDV (Graph Dot Visualizer)
**And** I can select one format per export operation

**Given** I select JSON as the export format
**When** I confirm the export with current graph view settings
**Then** a JSON file is downloaded containing:
- All visible nodes with their properties (name, type, entity ID)
- All visible edges with their relationship types
- Node sizes and positions from current zoom/pan state
- Graph metadata (export timestamp, filter settings applied)
**And** the file is named based on the central entity or export time (e.g., "graph-2026-06-16.json")

**Given** I select GDV as the export format
**When** I confirm the export with current graph view settings
**Then** a GDV-compatible DOT file is downloaded containing:
- Graph structure in Graphviz DOT language format
- Node styling information for visualization
- Edge relationship labels
- Layout coordinates from current view
**And** the file can be opened directly in GDV or Graphviz tools

**Given** I have applied filters (entity types, specific node selection)
**When** exporting a graph snapshot
**Then** only the filtered/selected nodes and edges are included in the export
**And** the export includes information about what was filtered

**Given** I'm viewing with custom zoom/pan position
**When** exporting as JSON
**Then** the node positions reflect my current view state (zoom level, pan offset)
**And** this allows me to reproduce the exact visualization I created

---


### Story 2.4: Download Relationship Lists for Articles/Research

As a journalist researching connections for an article,
I want to download curated relationship lists (CSV format),
So that I can analyze connection patterns in spreadsheets or reference them in my writing.

**Acceptance Criteria:**

**Given** I am viewing a graph with multiple relationships displayed
**When** I click the "Download Relationships" button
**Then** a dialog appears showing available download options:
- All visible relationships (filtered view)
- Selected entities and their connections
- Custom date range for historical relationships
**And** CSV format is the default export format

**Given** I select to export all visible relationships
**When** I confirm the download
**Then** a CSV file is downloaded containing:
- Source entity name, type, ID
- Target entity name, type, ID  
- Relationship type (family, donor, board seat, etc.)
- Start date and end date of relationship
- Any additional metadata (company industry, party name)
**And** the file is named appropriately (e.g., "relationships-web-of-politics.csv")

**Given** I want to focus on a specific politician's connections
**When** I select that politician as the center node before downloading
**Then** only relationships connected to that entity are included in the CSV
**And** both incoming and outgoing relationships are captured

**Given** I'm exporting relationships from a historical time period
**When** the timeline slider is positioned at a specific date
**Then** only relationships active during that timeframe are exported
**And** the CSV includes the date range of each relationship's validity

**Given** the relationship list is large (100+ rows)
**When** downloading
**Then** the file is generated in background with progress indicator
**And** once complete, automatic download begins to user's default downloads folder

---


### Story 2.5: Export Historical Datasets for Academic Analysis

As an academic researcher studying campaign finance evolution,
I want to export historical datasets for offline analysis and cross-referencing,
So that I can perform longitudinal studies, comparative analyses, and validate data integrity.

**Acceptance Criteria:**

**Given** I am in advanced exploration mode with historical data loaded
**When** I select a date range using the timeline slider (e.g., 2015-2020)
**Then** I see an "Export Historical Data" option become available
**And** I can choose export formats: CSV, JSON

**Given** I select to export all data from a historical period
**When** I confirm the export with format selection
**Then** a compressed archive file is downloaded containing:
- All donations within the selected date range
- All relationships active during that period
- Entity snapshots at regular intervals (quarterly)
- Metadata about the export scope and filters applied
**And** the archive includes a README.md explaining data structure

**Given** I want to focus on a specific type of data (e.g., only donations)
**When** I check "Donations Only" in the export dialog
**Then** only donation records from that historical period are included
**And** relationship types are preserved as metadata columns

**Given** I'm exporting a large dataset (>50,000 records)
**When** initiating the export
**Then** a progress bar shows estimated completion time
**And** the system batches the data to avoid browser memory issues
**And** on mobile devices, the download begins automatically upon completion

**Given** I want to include my custom filters in the export
**When** I have applied entity-type filters or other view settings
**Then** a JSON manifest file is included in the archive documenting:
- Filter settings used (entity types selected)
- Graph zoom/pan state at time of export
- Any custom selections made

**Given** there's an API rate limit on government sources affecting exports
**When** fetching historical data exceeds available cache
**Then** I see a warning that some data may be estimated or incomplete
**And** the system still proceeds with available cached data
**And** documentation notes which datasets used cached vs. live sources

---


### Story 2.6: Entity-to-Entity Pathfinding Tool

As a journalist investigating potential undisclosed connections,
I want to find relationships between any two entities using customizable hop limits,
So that I can discover indirect connections and understand hidden networks of influence.

**Acceptance Criteria:**

**Given** I am in advanced exploration view with the graph loaded
**When** I access the "Find Path" tool via menu button or keyboard shortcut (Cmd/Ctrl+P)
**Then** a dialog appears prompting me to enter:
- Source entity name or ID
- Target entity name or ID
**And** I can search for entities as I type

**Given** both source and target entities exist in the graph
**When** I specify a hop limit (e.g., 2, 3, or more)
**Then** the system searches for paths between the two entities up to that limit
**And** results are displayed showing each path found with:
- Sequence of entities visited
- Relationship types connecting them
- Dates when relationships were active

**Given** there are multiple valid paths between two entities
**When** the search completes
**Then** all paths up to the hop limit are displayed in a tree structure
**And** shorter paths are shown first, with longer paths indented underneath
**And** each path is tappable for visualization on the graph

**Given** I select a specific path from results
**When** clicking on it
**Then** the graph highlights all entities and edges in that path
**And** nodes in the path glow or change color to indicate selection
**And** relationship labels are emphasized to show how connections flow

**Given** no paths exist between two entities within my specified hop limit
**When** the search completes with zero results
**Then** I see a clear message: "No paths found between [Source] and [Target] within [N] hops"
**And** suggestions appear showing which entity types might need to be expanded
**And** statistics show total entities searched in that query

**Given** the path is very long (>6 hops)
**When** displaying results
**Then** a tooltip or side panel shows: "This represents an indirect connection spanning multiple relationships"
**And** key intermediate entities are highlighted for context (e.g., shared board seats, family links)

**Given** I'm on mobile device
**When** viewing pathfinding results
**Then** paths are displayed as collapsible accordion items
**And** long entity names wrap to fit screen width with scroll-to-read option

---


### Story 2.7: Filter and Search by Entity Type (Advanced Journalist Tools)

As a journalist focusing on specific types of entities in my investigation,
I want to search and display results filtered by entity type (companies, individuals, political parties),
So that I can systematically analyze relationships within specific sectors or organizations.

**Acceptance Criteria:**

**Given** I am in advanced exploration view with multiple entity types visible
**When** I access the entity-type filter control
**Then** a comprehensive filter panel appears showing:
- Checkboxes for each entity type (Individuals, Companies, Political Parties, Lobbying Firms)
- Count badges showing how many of each type are currently displayed
**And** "Reset to All Types" button is prominently displayed

**Given** I want to focus only on companies in my current view
**When** I uncheck all checkboxes except "Companies"
**Then** the graph filters to show only company nodes and their relationships
**And** individual politician nodes fade to dim or hidden state
**And** connections between non-company entities are automatically removed

**Given** I have applied entity-type filtering
**When** I want to apply additional filters (e.g., by industry, party)
**Then** the filter panel shows expandable sections:
- "Industry" section expands to show company industries
- "Party" section expands to show political parties
- "Lobbying Focus" section expands with lobbying areas of interest

**Given** I'm viewing companies specifically
**When** applying an industry filter (e.g., "Energy & Utilities")
**Then** only companies in that industry remain visible
**And** a badge appears on each filtered company showing its industry classification
**And** relationships to non-filtered industries are hidden but accessible via expand

**Given** I want to find connections starting from a specific entity type
**When** I select "Show Connections FROM [Entity Type]" dropdown
**Then** the graph highlights only relationships originating from that entity type
**And** incoming connections from other types are dimmed for comparison

**Given** I'm on mobile device
**When** viewing the filter panel
**Then** entity-type selection is simplified to a horizontal scrollable tab bar
**And** each tab shows count badge and current selection state
**And** expandable sections use accordion-style tap-to-expand interactions

---


### Story 2.8: Export Graph Snapshots or Relationship Lists for Journalistic Use

As a journalist preparing content for publication,
I want to download graph snapshots and relationship data in journalist-friendly formats,
So that I can include visualizations in articles and share source data with editors.

**Acceptance Criteria:**

**Given** I am viewing any graph with the export tools accessible
**When** I click "Export for Publication"
**Then** a multi-format package is prepared containing:
- High-resolution PNG snapshot of current view (1200x600 minimum)
- JSON data file with full node/edge information
- CSV relationship list for spreadsheet analysis
**And** a README.md file explaining what was exported and how to use the files

**Given** I select PNG format as primary export
**When** confirming the export
**Then** the graph is rendered at high resolution (retina-ready, ~300 DPI)
**And** labels are legible at publication scale
**And** a metadata file includes: export timestamp, filter settings, zoom level

**Given** I want journalist-specific annotations in my export
**When** I check "Include Journalist Notes" option
**Then** any handwritten or typed notes I've added to entities are included in the PNG
**And** a separate JSON file lists all annotated entities with their note text

**Given** I'm exporting for press release or public release
**When** selecting this export type
**Then** GDPR-safe exports are automatically prepared:
- Only publicly disclosed information is included (no private contact details)
- Data provenance statement is added to metadata
- Privacy notice text is appended to README.md

**Given** I want versioned exports for my publication process
**When** exporting multiple times during story development
**Then** each export includes a timestamp-based filename suffix
**And** previous exports are not overwritten (new files created)
**And** an "Export History" list shows all downloads from this session

---

## Epic 2 Summary

All stories for Epic 2 complete:
- ✅ Story 2.1: Advanced Graph Exploration with Pan/Zoom (FR4, UX-DR1)
- ✅ Story 2.2: Historical Timeline Slider Exploration (FR5, UX-DR3)
- ✅ Story 2.3: Export Graph Snapshots as JSON/GDV Formats (FR6)
- ✅ Story 2.4: Download Relationship Lists for Articles/Research (FR7)
- ✅ Story 2.5: Export Historical Datasets for Academic Analysis (FR8)
- ✅ Story 2.6: Entity-to-Entity Pathfinding Tool (FR18)
- ✅ Story 2.7: Filter and Search by Entity Type (Advanced Journalist Tools) (FR20, UX-DR2)
- ✅ Story 2.8: Export Graph Snapshots or Relationship Lists for Journalistic Use (FR23)

**FR Coverage:** FR4, FR5, FR6, FR7, FR8, FR18, FR20, FR23 all covered
**UX Requirements Covered:** 
- UX-DR1 (graph visualization pan/zoom) → Story 2.1
- UX-DR2 (entity-type filtering) → Story 2.7
- UX-DR3 (timeline slider) → Story 2.2
- UX-DR4 (responsive design) → All stories include mobile considerations

Ready to proceed to Epic 3: Voting Analysis & Influence Scoring


## Epic 3: Voting Analysis & Influence Scoring

*Goal: Enable users to understand and compare politicians' voting patterns with donor alignment*

### Story 3.1: Voting Analysis Tools - Compare Politicians' Votes Across Issues

As a citizen or researcher interested in political accountability,
I want to view and compare politicians' voting records across issues and topics,
So that I can see how different politicians voted on specific legislation and bills.

**Acceptance Criteria:**

**Given** I am viewing a politician's detail page
**When** I click "View Voting Record"
**Then** I see their complete voting history displayed in a filterable table with:
- Bill/Act name and short description
- Issue/topic category (e.g., taxation, environment, education)
- Vote outcome (Yes/Absent/No)
- Date of vote
- Position in Parliament/vote session

**Given** I want to narrow down the voting records
**When** I use the issue/topic filter dropdown
**Then** I see a list of available issues and topics with:
- Taxation & Finance
- Environment & Climate Change
- Education & Skills
- Health & Social Care
- Housing & Planning
- Transport & Infrastructure
- Justice & Home Affairs
**And** selecting one filters the table to show only votes on that topic

**Given** I want to see all politicians' votes on a specific issue
**When** I click "Compare with Other Politicians" button
**Then** a new view opens showing a comparison table:
- Rows: Different MPs/Peers (searchable dropdown)
- Columns: Issues from my selected list
- Cells: Vote outcome symbols (✓ for Yes, ✗ for No, ⊘ for Absent)
**And** I can select up to 5 politicians for comparison at once

**Given** two politicians have voted differently on the same issue
**When** viewing their side-by-side comparison
**Then** divergent votes are highlighted in a contrasting background color
**And** the difference is marked with arrows or highlighting

**Given** a politician was absent from multiple votes on an issue
**When** viewing their voting record
**Then** absences are counted and shown as: "Absent from X of Y votes on this topic"
**And** reasons for absence (if documented) appear next to each absentee vote

---


**Given** I'm on mobile device viewing the voting record table
**When** the table has many rows (more than 10 votes)
**Then** the table scrolls vertically while headers remain fixed at top
**And** issue/topic categories are shown as compact pills/tabs instead of full column labels
**And** vote outcome is shown with icons (✓/✗/⊘) instead of text

---

### Story 3.2: Donor Alignment Percentages - See How Politicians Align With Their Donors

As a citizen concerned about political influence,
I want to see donor alignment percentages for politicians' votes (80% threshold),
So that I can identify when a politician consistently votes with their donors' interests.

**Acceptance Criteria:**

**Given** I am viewing a politician's detail page with voting data loaded
**When** the page loads and voting analysis is available
**Then** I see a "Donor Alignment Analysis" section with:
- Overall alignment percentage (e.g., "75% of votes align with top donors")
- Threshold indicator showing when alignment becomes "high" (80%+)
- Time period covered by the analysis

**Given** there are 10+ significant donors to analyze
**When** calculating donor alignment
**Then** I see a breakdown:
- Top donors who gave £5,000+ (significant threshold)
- Total votes by these donors on specific issues
- Politician's vote outcome vs each donor's position
- Alignment percentage for each issue

**Given** the politician has 80%+ alignment with donors on a topic
**When** viewing their voting record
**Then** that specific section is highlighted with:
- "High Donor Alignment (80%+)" banner
- Alert icon or badge
- Explanation text: "Politician consistently votes with top donor positions"

**Given** I want to see which donors have highest alignment
**When** clicking on the alignment percentage
**Then** a modal opens showing:
- Donor names sorted by alignment percentage (descending)
- Alignment % for each donor-topics pair
- Number of shared votes
- Date range of analyzed votes

**Given** I want to filter donors by giving threshold
**When** using the "Filter by Donation Threshold" dropdown
**Then** options include:
- "All Donors" (no minimum threshold)
- "Significant Donors" (£5,000+)
- "Major Donors" (£20,000+)
**And** selecting a filter updates the alignment calculations

---


**Given** I'm on mobile device viewing donor alignment analysis
**When** the analysis results are displayed
**Then** key metrics appear as large, tappable cards:
- "Overall Alignment %" card (big number)
- "High Alignment Donors" list (scrollable compact list)
- Threshold badges showing when alignment is significant

---

### Story 3.3: Compare Voting Patterns Across Politicians

As a journalist researching political voting trends,
I want to compare voting patterns across multiple politicians systematically,
So that I can identify voting blocs or independent voters for my analysis.

**Acceptance Criteria:**

**Given** I am in the voting analysis comparison view
**When** searching for politicians to compare
**Then** a search bar appears where I can enter:
- Politician names (searched across all jurisdictions)
- Constituency names
- Party names
**And** results show matching politicians with jurisdiction badges

**Given** I have selected 2+ politicians for comparison
**When** clicking "Compare Voting Patterns"
**Then** a multi-politician view appears showing:
- Side-by-side columns for each politician
- Rows of major issues/topics (from dropdown)
- Vote outcomes color-coded (green=Yes, red=No, gray=Absent)
- Alignment percentages shown as gauges or progress bars

**Given** two politicians share 70%+ identical votes on an issue list
**When** viewing the comparison matrix
**Then** they are flagged as "Voting Bloc" with a badge
**And** I see "This politician pairs with X others in voting patterns" indicator

**Given** one politician consistently opposes all others on multiple issues
**When** analyzing the voting pattern matrix
**Then** that politician is highlighted as potential outlier
**And** system suggests: "[Politician Name] voted differently from peers on Y% of issues"

**Given** I want to export this comparison for publication
**When** clicking "Export Comparison" button
**Then** a CSV file is downloaded containing:
- Politicians compared (names, constituencies)
- Issues/topics analyzed
- Individual vote outcomes per politician
- Overall alignment percentages
**And** file is named appropriately for citation in articles

---


**Given** I'm on mobile device viewing the politician comparison view
**When** multiple politicians are displayed in columns
**Then** the layout switches to a vertical accordion format:
- Politician name as header for each section
- Issues listed with compact vote indicators below each name
- Collapse/expand functionality for detailed views

---

### Story 3.4: Calculate and Display Influence Scores Ranking Politicians by Donor Concentration and Connection Diversity

As a researcher analyzing political power dynamics,
I want to see influence scores ranking politicians by donor concentration and connection diversity,
So that I can identify key influencers in the political network.

**Acceptance Criteria:**

**Given** I am viewing the voting analysis view with influence scoring enabled
**When** clicking "Show Influence Rankings" button
**Then** a leaderboard appears showing all politicians ranked by combined influence score

**Given** each politician has an influence score calculated
**When** viewing their detail or ranking view
**Then** the influence score is displayed as:
- **Donor Concentration Score (0-100):** Higher = more concentrated donations from fewer donors
  - Formula: Based on percentage of total donations coming from top X donors
  - High score (80-100): Politician receives most funding from small donor pool
  - Low score (0-30): Politician's donations are well-diversified
  
**And**
- **Connection Diversity Score (0-100):** Higher = more diverse relationship types and connections
  - Factors: Number of distinct relationship types, number of different entity categories connected
  - High score (80-100): Politician has many different connection types (family + donors + board seats + etc.)
  - Low score (0-30): Politician's network is narrow or single-dimension

**Given** I want to see the components of the influence score
**When** viewing a politician's ranking entry
**Then** expandable details show:
- Donor concentration breakdown (top 5 donors and their percentages)
- Connection diversity breakdown (count of each relationship type)
- Visual bar charts showing each component's contribution

**Given** I'm filtering to see only politicians above a certain influence threshold
**When** using the "Minimum Influence Score" filter
**Then** options include:
- "Show All" (no threshold)
- "High Influence (80+)" 
- "Medium Influence (50-79)"
- "Low Influence (<50)"
**And** applying the filter updates the ranking list in real-time

---


**Given** I want to export the influence score rankings for research analysis
**When** clicking "Export Rankings" button
**Then** a CSV file is downloaded containing:
- Politician name and ID
- Donor Concentration Score (0-100)
- Connection Diversity Score (0-100)
- Combined Influence Score
- Top 5 donor names and percentages
- Relationship type count breakdown

---

### Story 3.4b: Display Influence Scores on Politician Profile Pages

As a citizen researching political influence,
I want to see influence scores displayed directly on politician profile pages,
So that I can immediately understand the key influencers without navigating to separate ranking views.

**Acceptance Criteria:**

**Given** I am viewing any politician's detail page
**When** the page loads with voting data available
**Then** an "Influence Score" section appears in the header or sidebar showing:
- Combined influence score as a large number (e.g., "85/100")
- Donor concentration sub-score with gauge indicator
- Connection diversity sub-score with gauge indicator
- Brief explanation: "High influence from concentrated donor support and diverse connections"

**Given** I want to see what drives this politician's influence score
**When** clicking the "See Breakdown" link near the influence score
**Then** an expandable panel appears showing:
- Donor concentration chart (pie or bar showing top contributors' share)
- Connection diversity breakdown (count of each relationship type)
- Interpretation text explaining what the score means in plain language

**Given** a politician has high donor concentration (>80)
**When** viewing their influence score
**Then** an alert badge appears: "Note: Politician receives most funding from small donor pool"
**And** tooltip explains: "This may indicate closer relationships with specific interests"

**Given** I'm on mobile device
**When** viewing the politician detail page with influence scores
**Then** the influence score widget is displayed as a compact card near the top of the page
**And** sub-scores are shown in smaller, stacked gauges below the main score
**And** expand/collapse functionality uses simple tap interactions

---

## Epic 3 Summary

All stories for Epic 3 complete:
- ✅ Story 3.1: Voting Analysis Tools - Compare Politicians' Votes Across Issues (FR9)
- ✅ Story 3.2: Donor Alignment Percentages - See How Politicians Align With Their Donors (FR10)
- ✅ Story 3.3: Compare Voting Patterns Across Politicians (FR21)
- ✅ Story 3.4a/b: Calculate and Display Influence Scores (FR13)

**FR Coverage:** FR9, FR10, FR21, FR13 all covered
**UX Requirements Covered:** UX-DR4 (responsive design applied throughout)

Ready to proceed to Epic 4: Entity Detail Pages & Relationship Timeline


**And** each detail page shows:
- **Connected Entities List:** Shows all entities connected to this one with relationship types
- **Relationship Timeline Link:** Button or link to see "Full Relationship Timeline" for this entity
- **External Links Section:** Any relevant external resources (company website, LinkedIn profile)

**Given** I'm viewing a company detail page and want to see connections
**When** clicking "View Company Connections" button
**Then** the view expands to show:
- Board member connections (individuals)
- Family ties of executives
- Other companies in same industry or with shared board seats
- Political party connections through memberships

---

### Story 4.2: Show Relationship Timeline Visualizing How Connections Evolved Over Time

As a researcher studying political finance evolution,
I want to see relationship timelines showing when connections between entities started and ended,
So that I can understand how relationships formed, persisted, or dissolved over the years.

**Acceptance Criteria:**

**Given** I am viewing an entity's detail page with active connections
**When** clicking "View Relationship Timeline" or timeline tab
**Then** a timeline view appears showing all relationships as horizontal bars on a date axis

**Given** I'm viewing the timeline for a specific entity (e.g., an MP)
**When** the page loads
**Then** I see a vertical list of connections with each showing:
- Related entity name and type badge
- Relationship type icon and label (Family, Donation, Board Seat, etc.)
- Start date marker on timeline
- End date marker or "Present" indicator if still active
- Duration badge showing years spanned (e.g., "2015 - Present")

**Given** a connection has existed for many years (10+)
**When** viewing the relationship timeline entry
**Then** an age badge appears: "Active since [Year] — [N] years of connection"
**And** tooltip explains: "This long-standing relationship may indicate established influence networks"

**Given** a connection has ended in the past
**When** viewing that timeline entry
**Then** it shows:
- End date clearly marked
- Relationship duration (e.g., "2010 - 2018")
- Optional note explaining why connection ended (if documented)

**Given** I want to filter the timeline by relationship type
**When** using the timeline filter dropdown
**Then** options include:
- "All Relationships" (default)
- "Family Ties Only"
- "Donations Only"
- "Board Seats Only"
- "Lobbying Connections Only"
- "Media Appearances Only"

**Given** I want to filter by time period for historical context
**When** using the timeline date range filter
**Then** selecting a start and end date shows only relationships within that period
**And** entries outside the range are dimmed but still visible for context

---


**Given** there are many relationships (20+) on a single entity's timeline
**When** viewing the full list
**Then** I see paginated or scrollable timeline with:
- First 10 entries fully visible above fold
- "Load More" button to reveal additional connections
- Pagination controls showing total count

**Given** I'm on mobile device
**When** viewing the relationship timeline
**Then** the layout adapts with:
- Timeline bars displayed as vertical stack (top to bottom) instead of horizontal
- Each connection card shows all essential info in compact format
- Date range badges are prominent and tappable for quick navigation

---

### Story 4.3: Explore Detailed Profiles of Any Connected Entity

As a journalist investigating a specific company or individual,
I want to explore deep dives into any connected entity when exploring from graph nodes,
So that I can follow connections deeper into the network for investigative stories.

**Acceptance Criteria:**

**Given** I am viewing an entity detail page after clicking from a relationship link
**When** navigating through the breadcrumb trail (Home > Politician X > Company Y)
**Then** the path is visible showing my navigation history: "Web of Politics / [Politician] / [Company]"

**Given** I want to see how I arrived at this page from relationships
**When** viewing an entity detail page
**Then** a "How We Got Here" section shows:
- Recent connections that link back to this entity
- Path descriptions like "Connected to Politician X via board seat at Company Y (2015-2019)"

**Given** I want to share information about this entity with editors or readers
**When** clicking "Share This Entity" button
**Then** options appear:
- Generate permalink to this entity's page
- Email entity summary to colleague
- Export as PDF for print article inclusion
**And** generated links are clean, canonical URLs suitable for citation

**Given** I want to see recent activity on this entity's profile
**When** viewing the detail page and data is available
**Then** an "Activity Feed" section shows:
- Recent donations to/from this entity (if applicable)
- New connections discovered or validated
- Community contributions about this entity

---


**Given** I'm on mobile device viewing entity detail pages
**When** the content is extensive (multiple sections)
**Then** a sticky navigation bar appears at top showing:
- Entity name and key metric highlight
- Quick actions: Back to Graph, Share, Export Timeline, View Connections

---

## Epic 4 Summary

All stories for Epic 4 complete:
- ✅ Story 4.1: Create Entity Detail Pages with Deep Dives (FR11)
- ✅ Story 4.2: Show Relationship Timeline Visualizing How Connections Evolved Over Time (FR12)
- ✅ Story 4.3: Explore Detailed Profiles of Any Connected Entity (Supporting Feature for FR11/12)

**FR Coverage:** FR11, FR12 all covered
**UX Requirements Covered:** UX-DR1 (graph visualization), UX-DR4 (responsive design applied throughout)

Ready to proceed to Epic 5: Community Engagement System


**Given** I'm submitting a connection and clicking "Submit"
**When** the form has all required fields filled
**Then** the submission is processed and I see:
- Success confirmation message: "Your submission has been received for review"
- Submission ID shown (e.g., "SUB-2026-0616-001") for tracking
**And** a redirect to my contributions page or back to previous view

**Given** I'm on mobile device filling out the form
**When** viewing the submission form
**Then** it displays in a single-column layout with:
- Large, tappable input fields (44x48px minimum touch targets)
- Date pickers using calendar popover for easy selection
- Text areas with visible character counts
- Clear submit button at bottom of viewport

---

### Story 5.2: Build Moderation Queue System for Admin Panel to Review and Validate Submissions

As a community moderator,
I want to review submitted connections in a moderation queue with context about why they were flagged,
So that I can validate submissions against trusted sources and maintain data quality.

**Acceptance Criteria:**

**Given** I am logged in as a moderator or admin user
**When** accessing the moderation queue dashboard
**Then** I see a list of pending submissions with key information:
- Submission ID and timestamp
- Suggested relationship type
- Source and Target entities (with entity type badges)
- Confidence level rating from submitter
- Evidence summary (first 100 characters)

**Given** there are many unreviewed submissions (>20)
**When** viewing the moderation queue
**Then** I see pagination controls or "Load More" button to view additional items
**And** a counter shows: "[N] pending reviews" in the navigation header

**Given** I want to review a specific submission
**When** clicking on it from the queue list
**Then** a detailed review panel appears showing:
- Complete submission form data (all fields)
- Supporting evidence links and attachments (if any)
- Suggested confidence level with submitter's reasoning
- Flag notes or warnings if community flags were attached

**Given** I'm reviewing a connection and want to understand the entities better
**When** clicking on either entity name in the submission
**Then** I see a collapsible card showing:
- Entity's key facts and metadata
- Existing connections to/from this entity
- Related controversies or notable relationships (if any)

---


**Given** I want to accept a submission after review
**When** clicking "Validate" button
**Then** the submission is marked as reviewed and validated:
- Status changes to "Validated"
- Date of validation recorded
- Optional notes about why it was validated (text area)
**And** if validated, the connection data is prepared for database insertion with submitter credited

**Given** I want to reject a submission after review
**When** clicking "Reject" button
**Then** I must provide required rejection reason:
- Dropdown options: "Cannot Verify", "Insufficient Evidence", "Duplicate", "Data Already Exists", "Other"
- Text area for additional comments explaining the rejection

**Given** I've rejected a submission
**When** saving the rejection
**Then** the connection is not added to database but flagged as "Rejected - Insufficient Evidence"
**And** submitter receives notification with explanation

**Given** there are submissions flagged by community members
**When** viewing the moderation queue
**Then** flagged items have a prominent warning banner:
- "Community Flagged — Requires Priority Review"
- Number of community flags displayed as badge (e.g., "⚠️ 3 flags")
- Reason for flag shown in collapsible section

---

### Story 5.3: Validate Community Submissions Against Trusted Sources

As a community moderator,
I want to validate submitted connections by cross-checking against trusted sources before accepting them,
So that I can ensure data integrity and maintain high-quality information on the platform.

**Acceptance Criteria:**

**Given** I am reviewing a submission in moderation queue
**When** clicking "Check Sources" button
**Then** an automated source check is initiated which:
- Scans UK government APIs (Parliament.uk, Electoral Commission) for matching records
- Checks Companies House API for company-related submissions
- Searches web archive for historical data if primary sources unavailable
**And** results appear within 5 seconds (or loading indicator shown during processing)

**Given** a trusted source confirms the submission exists
**When** automated check completes with positive result
**Then** I see: "✓ Confirmed by Electoral Commission / Parliament.uk" badge
**And** link to primary source record appears for reference
**And** validation confidence is increased automatically

**Given** no primary source can confirm but secondary sources exist
**When** automated check reports ambiguous results
**Then** I see: "⚠️ Not confirmed by official source - review recommended" indicator
**And** list of secondary sources found (news articles, blog posts, etc.) appears for my manual verification

**Given** the submission cannot be verified in any trusted source
**When** automated check fails or returns no matches
**Then** I see: "✗ No source confirmation available" warning
**And** option to manually verify via alternative methods appears if needed

---


**Given** I've completed source verification (automated or manual)
**When** making my validation decision
**Then** both automated and manual check results are recorded:
- Source URLs linked in the validation log
- Check date and who performed it (moderator name or system bot)
- Duration of verification process

---

### Story 5.4: Validate Community Submissions Against Trusted Sources (Manual Verification Mode)

As a community moderator with advanced permissions,
I want to manually verify submissions using multiple access methods when APIs are unavailable,
So that I can still validate connections even during API outages or rate limit issues.

**Acceptance Criteria:**

**Given** automated source checking is unavailable (API downtime or rate limited)
**When** the moderator clicks "Manual Verification" on a submission
**Then** a manual research panel opens showing:
- List of alternative data sources with current status badges:
  - ✓ Online (primary preferred source)
  - ⚠️ Rate Limited (use with caution)
  - ✗ Offline (requires manual lookup)

**Given** I'm in manual verification mode
**When** clicking a source to open it
**Then** the system opens that source in a new browser tab:
- Government API endpoints (when available)
- Web archive pages (e.g., Wayback Machine for historical data)
- Alternative public datasets
**And** results are automatically summarized and returned when I close the tab

**Given** multiple sources confirm the same relationship
**When** I've verified through at least two independent sources
**Then** a "Manually Verified" badge appears next to automated check result
**And** all verification URLs are logged in the submission record

**Given** a source is currently rate limited or offline
**When** attempting to access it
**Then** I see: "[Source Name] - Temporarily Unavailable. Trying fallback..."
**And** system automatically switches to next available source after 3-second delay
**And** attempts up to 3 fallback sources before giving up

---


**Given** I want documentation of my manual verification for audit purposes
**When** completing a manual source check
**Then** notes are automatically captured and stored with the submission:
- Timestamp of when check was performed
- Which sources were accessed (and whether they worked)
- Summary of findings from each source

---

## Epic 5 Summary

All stories for Epic 5 complete:
- ✅ Story 5.1: Create Community Submission Form for Missing Connections (FR15, UX-DR5)
- ✅ Story 5.2: Build Moderation Queue System for Admin Panel to Review and Validate Submissions (FR16, UX-DR6)
- ✅ Story 5.3: Validate Community Submissions Against Trusted Sources (Automated) (Supporting Feature for FR16)
- ✅ Story 5.4: Manual Verification Mode for Moderators (Additional Feature for FR16/SCALABILITY)

**FR Coverage:** FR15, FR16 covered; FR19 partially supported by Stories 5.3 & 5.4
**UX Requirements Covered:** 
- UX-DR5 (community submission form validation) → Story 5.1
- UX-DR6 (moderation queue with context about why flagged) → Story 5.2

Ready to proceed to Epic 6: Platform Quality & Accessibility


**Given** I'm viewing a detailed page (politician profile, entity details) on mobile
**When** the content is extensive with many sections
**Then** sticky header navigation appears at top showing:
- Current location in hierarchy (breadcrumbs)
- Quick actions: Back to Graph, Share, Export
**And** collapsible sections use accordion-style tap-to-expand interactions

**Given** I'm on a tablet device (768px < screen width < 1024px)
**When** viewing the platform
**Then** adaptive layout shows:
- Two-column layouts where appropriate (e.g., sidebar with quick stats, main content area)
- Larger graph views similar to desktop but optimized for touch
- Touch gestures work naturally (pinch-zoom, multi-touch selection)

**Given** I'm navigating through a list of search results on mobile
**When** viewing cards in the results list
**Then** each card is tappable and shows:
- Key information prominently (name, party, role)
- Action buttons (e.g., "View Connections", "Donation Overview") arranged horizontally at bottom
- Smooth transitions between pages

---


### Story 6.2: Performance Optimization for Large Historical Datasets

As a journalist or researcher analyzing large datasets,
I want the system to handle historical data (2005-present) without degradation in query response times,
So that I can explore complex graphs and run queries efficiently even with millions of relationships.

**Acceptance Criteria:**

**Given** I am viewing a graph with many nodes (>100 connections displayed)
**When** the page loads or pans around
**Then** the interface remains responsive with no perceptible lag
**And** loading time is under 2 seconds from graph data request to full render

**Given** I'm searching for a politician or entity
**When** submitting a search query
**Then** results appear within 1 second (using Redis cache if available)
**And** if not cached, initial results show within 3 seconds with full data loading in background

**Given** there are millions of relationships in the Neo4j database
**When** running queries that span large portions of the graph
**Then** Neo4j indexes and query optimization ensure:
- Response times scale predictably (O(log n) complexity for node/relationship lookups)
- Time-series graphs render efficiently with progressive loading

**Given** I'm exporting historical data for academic analysis
**When** requesting large datasets (>50,000 records)
**Then** the backend processes and streams data efficiently:
- Background job processes export request
- Progress indicator shows estimated completion time
- File downloads via HTTP chunking to avoid timeout issues
**And** system doesn't block UI during large exports (async processing)

---


### Story 6.3: Security & GDPR Compliance for Publicly Disclosed Information

As a user accessing political data,
I want the platform to comply with GDPR requirements for handling publicly disclosed personal information about politicians and donors,
So that privacy regulations are respected while providing transparency.

**Acceptance Criteria:**

**Given** I am viewing politician or donor information on the platform
**When** accessing publicly available records
**Then** only publicly disclosed information is displayed:
- No private contact details (home addresses, personal phone numbers)
- Only publicly registered entities and information from official sources
**And** clear disclaimer visible: "This site displays only publicly disclosed information"

**Given** I'm submitting data as a community contributor
**When** filling out the submission form
**Then** GDPR-compliant terms apply:
- User agrees to submit only publicly available information
- Data provenance is recorded (source URLs documented)
- No PII requested from community submissions

**Given** there are cookies or tracking on the platform
**When** accessing the site for the first time
**Then** cookie consent banner appears with:
- Clear explanation of what data is collected
- Options to accept essential cookies only or manage preferences
- Link to full privacy policy

**Given** I'm in an EU or GDPR jurisdiction
**When** viewing any personal information
**Then** a footer note states: "Data from UK sources (GDPR compliant) - Only publicly available information displayed per data protection requirements"

**Given** the platform scrapes government APIs
**When** making requests to external sources
**Then** compliance measures are in place:
- Respect robots.txt on all scraped sites
- Use official APIs first when available (rate limiting, caching)
- Clear data provenance attribution for scraped content

---


### Story 6.4: Infrastructure Reliability with Automated Data Ingestion Fallbacks

As a journalist relying on the platform for accurate, current information,
I want automated data ingestion from government APIs to have fallback mechanisms when sources change or become unavailable,
So that data remains current even during API changes or outages.

**Acceptance Criteria:**

**Given** I am viewing politician donation data
**When** the primary source (Electoral Commission API) is responding
**Then** live data is displayed with "Last updated: [timestamp]" indicator

**Given** a government API has rate limited my requests
**When** attempting to fetch fresh donation data
**Then** system automatically uses cached data if within validity window:
- Cache TTL respects source API freshness requirements (e.g., 24h for political donations)
- User sees: "Data from cache - Source temporarily unavailable" notice

**Given** a government website changes its API endpoint or format
**When** the scraper detects response errors or schema mismatches
**Then** fallback mechanisms trigger automatically:
- System logs which source failed and why
- Alternate access methods are tried (API v1 → API v2, HTML scraping → structured data)
- If no alternative works, graceful degradation with partial data still served

**Given** the main ingestion pipeline has encountered an error
**When** monitoring detects pipeline failure
**Then** alert notifications are sent to designated channels:
- Slack/email alerts to tech team
- Dashboard indicator showing last successful run time
- Admin panel shows which source is currently experiencing issues

---


### Story 6.5: Data Integrity Validation for Historical Datasets

As an academic researcher using the platform for analysis,
I want historical datasets to be validated for accuracy before export to researchers,
So that I can trust the data integrity in my publications and comparative studies.

**Acceptance Criteria:**

**Given** I am exporting historical data from 2005 onwards
**When** requesting dataset export
**Then** validation checks run before export completes:
- Schema validation (all required fields present)
- Duplicate detection across records
- Data type consistency checks
**And** a quality report is generated with results

**Given** the exported dataset has passed validation
**When** user downloads the file
**Then** metadata includes:
- Validation score percentage (e.g., "98% complete, 100% validated")
- Timestamp of validation run
- Number of records processed
- Any warnings or issues noted (with links to see details)

**Given** I want to verify the accuracy of exported data
**When** viewing the quality report
**Then** it shows:
- Sample random record checks with validation results
- Cross-references to primary sources used
- Known limitations and caveats

**Given** there are detected inconsistencies in historical records
**When** validation finds data quality issues
**Then** warnings are included in export metadata:
- "Records X-Y have conflicting source dates (flagged for review)"
- Links to flagged records in admin panel
- Recommendations for manual verification if needed

---


### Story 6.6: Validation Transparency Layer with Public Feed

As a citizen wanting to understand data quality,
I want to see a public feed of recent validations, corrections, and community contributions,
So that I can trust the platform and see how data improves over time.

**Acceptance Criteria:**

**Given** I am visiting any page on the platform
**When** viewing the footer or dedicated section
**Then** a "Data Quality Feed" appears showing recent activity:
- "✓ Validated new connection between [Entity A] and [Entity B]"
- "✗ Corrected donation record for [Politician Name]"
- "⚠️ Flagged potential duplicate entity in review"
**And** entries show timestamps and contributor names (anonymized if needed)

**Given** I want to see validation statistics
**When** clicking on a feed entry or viewing the summary
**Then** statistics are displayed:
- Total validations completed today/week/month
- Percentage of submissions approved vs rejected
- Average time from submission to validation

---


### Story 6.7: Data Migration Support for Historical Dataset Loading

As a developer or sysadmin setting up the platform,
I want historical datasets (2005-present) to be loadable with batch processing capability,
So that the platform can start with comprehensive historical data.

**Acceptance Criteria:**

**Given** I am configuring the system to ingest historical data
**When** loading dataset files from 2005 onwards
**Then** backend supports batch processing:
- Dataset loaded in chunks (e.g., 10,000 relationships per batch)
- Progress indicator shows batches completed and remaining
- Transaction logs record successful/failed batches

**Given** the historical dataset is very large (>10 million records)
**When** initiating load job
**Then** system estimates completion time and allows background processing:
- CLI command or admin API endpoint accepts file upload
- Job queued with priority settings (low for initial loads)
- Completion notification sent via email/webhook

**Given** data needs validation before being committed
**When** importing historical datasets
**Then** dual-write strategy is used:
- New records written to staging table first
- Validation checks run on staged data
- Validated records merged into production with deduplication

---


### Story 6.8: Backend/Frontend Service Separation with Independent Docker Images

As a DevOps engineer deploying the platform,
I want both backend and frontend services to be packaged into separate Docker images for independent deployment,
So that I can update, scale, or rollback each service independently without affecting the other.

**Acceptance Criteria:**

**Given** I am building the project with all dependencies available
**When** running the build command
**Then** two separate containers are produced:
- `web-of-politics-backend`: Java Spring Boot application with Neo4j/PostgreSQL client libraries, Redis connector
- `web-of-politics-frontend`: React TypeScript application with Node.js runtime

**Given** I'm configuring Docker Compose for local development
**When** starting the stack
**Then** both services start independently:
- Backend connects to Neo4j container (or uses embedded if configured)
- Frontend runs dev server or builds static files served by backend
**And** each service can be stopped/started individually via docker-compose commands

**Given** I'm deploying to production environment
**When** building release images
**Then** Docker multi-stage builds are used:
- Backend: Build stage (Maven/Gradle) → Runtime stage (JRE 17 slim)
- Frontend: Build stage (Node.js) → Runtime stage (nginx/alpine with static files)

---


### Story 6.9: Testing Strategy Implementation with Multiple Frameworks

As a developer writing and reviewing code,
I want testing strategy implemented with JUnit/Mockito for Java backend, Jest/Vitest for frontend components, Playwright for E2E scraping workflows,
So that quality is maintained throughout development with appropriate test coverage.

**Acceptance Criteria:**

**Given** I am developing the Spring Boot backend service
**When** writing new features or refactoring
**Then** JUnit tests can be written with:
- Integration tests using @SpringBootTest for full-stack scenarios
- Unit tests using @InjectMocks for isolated component testing
- Mockito for mocking external dependencies (APIs, databases)

**Given** I am developing the React frontend application
**When** writing component tests
**Then** Vitest/Jest tests can be written with:
- Component rendering tests using Testing Library patterns
- Unit tests for utility functions and business logic
- Mock data fixtures for consistent test scenarios

**Given** I am testing scraping workflows end-to-end
**When** running E2E tests in CI/CD pipeline
**Then** Playwright tests validate:
- Full browser automation for scraping operations
- Data accuracy verification against expected values
- Error handling when sources are unavailable

---


### Story 6.10: API Contracts and Monitoring with Health Checks

As a system integrator or monitoring engineer,
I want RESTful endpoints for data queries and submissions with JSON responses, plus data pipeline health monitoring with alerting on ingestion failures,
So that external systems can integrate with the platform and operational issues are caught early.

**Acceptance Criteria:**

**Given** I am making requests to backend API endpoints
**When** calling a valid REST endpoint (e.g., GET /api/politicians/{id})
**Then** JSON responses are returned with appropriate status codes:
- 200 OK for successful queries
- 201 Created for new submissions
- 400 Bad Request for invalid input
- 403 Forbidden for unauthorized access to protected resources

**Given** I am monitoring the data pipeline health
**When** viewing the system status dashboard
**Then** real-time metrics are available:
- Number of successful scrapes in last hour/day
- Failed ingestion attempts with error counts
- Average latency per API endpoint (P50, P95, P99)

**Given** there's an ingestion failure that needs attention
**When** the monitoring system detects it
**Then** alerting triggers via configured channels:
- Slack webhook notification to #alerts channel
- Email to ops team for critical failures (>3 consecutive failures)
- Status page updated with incident details (if statuspage.io configured)

---


### Story 6.11: OWASP Security Scanning and Vulnerability Management

As a security-conscious developer or auditor,
I want automated vulnerability scanning using OWASP ZAP,
So that the platform is protected against common web vulnerabilities before deployment.

**Acceptance Criteria:**

**Given** I am preparing the application for production deployment
**When** running the security scan in CI/CD pipeline
**Then** OWASP ZAP performs:
- Automated vulnerability scanning of API endpoints
- Cross-site scripting (XSS) detection in frontend code
- SQL injection prevention checks on backend queries
- Authentication/authorization vulnerability testing

**Given** vulnerabilities are found during security scanning
**When** scan completes with findings
**Then** results are categorized by severity:
- Critical: Must fix before deployment (e.g., exposed API keys, broken auth)
- High: Fix in next sprint (e.g., XSS vectors, broken CSRF tokens)
- Medium: Track and address when feasible (e.g., outdated libraries)
- Low: Accept risk if justified (document rationale)

**Given** there are critical or high severity vulnerabilities
**When** CI pipeline completes security scan
**Then** deployment is blocked automatically until resolved
**And** remediation notes are generated with code snippets and recommendations

---


### Story 6.12: Monitoring System with Pipeline Health Alerts

As an operations engineer,
I want data pipeline health monitoring with alerting on ingestion failures,
So that I can respond quickly to scraping issues and API changes from government sources.

**Acceptance Criteria:**

**Given** the data ingestion pipeline is running
**When** a source API responds with errors or times out
**Then** metrics are recorded:
- Failed request count incremented in monitoring system (e.g., Prometheus/Grafana)
- Last successful scrape timestamp updated
- Alert condition evaluated against thresholds

**Given** failure rate exceeds configured threshold (>10% of requests failing)
**When** monitoring detects sustained degradation
**Then** PagerDuty/Slack alert fires with context:
- Source name and type of error (HTTP 429, 503, parse error)
- Duration of failure window (e.g., "last 15 minutes")
- Suggested fallback actions in alert message

**Given** I want to view historical pipeline health
**When** accessing the monitoring dashboard
**Then** time-series graphs show:
- Successful scrapes per minute over selected period
- Failed attempts with error categorization
- Source availability heatmap showing which sources are currently online/offline

---

## Epic 6 Summary

All stories for Epic 6 complete:
- ✅ Story 6.1: Mobile-Responsive Design with Touch-Friendly Controls (FR14)
- ✅ Story 6.2: Performance Optimization for Large Historical Datasets (NFR1, NFR6, NFR8)
- ✅ Story 6.3: Security & GDPR Compliance for Publicly Discolved Information (NFR3)
- ✅ Story 6.4: Infrastructure Reliability with Automated Data Ingestion Fallbacks (NFR6, NFR7)
- ✅ Story 6.5: Data Integrity Validation for Historical Datasets (NFR8)
- ✅ Story 6.6: Validation Transparency Layer with Public Feed (NFR9)
- ✅ Story 6.7: Data Migration Support for Historical Dataset Loading (Additional requirement)

### Story 6.7: Data Migration Support for Historical Dataset Loading

As a developer or sysadmin setting up the platform,
I want historical datasets (2005-present) to be loadable with batch processing capability,
So that the platform can start with comprehensive historical data.

**Acceptance Criteria:**

**Given** I am configuring the system to ingest historical data
**When** loading dataset files from 2005 onwards
**Then** backend supports batch processing:
- Dataset loaded in chunks (e.g., 10,000 relationships per batch)
- Progress indicator shows batches completed and remaining
- Transaction logs record successful/failed batches

**Given** the historical dataset is very large (>10 million records)
**When** initiating load job
**Then** system estimates completion time and allows background processing:
- CLI command or admin API endpoint accepts file upload
- Job queued with priority settings (low for initial loads)
- Completion notification sent via email/webhook

**Given** data needs validation before being committed
**When** importing historical datasets
**Then** dual-write strategy is used:
- New records written to staging table first
- Validation checks run on staged data
- Validated records merged into production with deduplication

---

### Story 6.8: Backend/Frontend Service Separation with Independent Docker Images

As a DevOps engineer deploying the platform,
I want both backend and frontend services to be packaged into separate Docker images for independent deployment,
So that I can update, scale, or rollback each service independently without affecting the other.

**Acceptance Criteria:**

**Given** I am building the project with all dependencies available
**When** running the build command
**Then** two separate containers are produced:
- `web-of-politics-backend`: Java Spring Boot application with Neo4j/PostgreSQL client libraries, Redis connector
- `web-of-politics-frontend`: React TypeScript application with Node.js runtime

**Given** I'm configuring Docker Compose for local development
**When** starting the stack
**Then** both services start independently:
- Backend connects to Neo4j container (or uses embedded if configured)
- Frontend runs dev server or builds static files served by backend
**And** each service can be stopped/started individually via docker-compose commands

**Given** I'm deploying to production environment
**When** building release images
**Then** Docker multi-stage builds are used:
- Backend: Build stage (Maven/Gradle) → Runtime stage (JRE 17 slim)
- Frontend: Build stage (Node.js) → Runtime stage (nginx/alpine with static files)

---

### Story 6.9: Testing Strategy Implementation with Multiple Frameworks

As a developer writing and reviewing code,
I want testing strategy implemented with JUnit/Mockito for Java backend, Jest/Vitest for frontend components, Playwright for E2E scraping workflows,
So that quality is maintained throughout development with appropriate test coverage.

**Acceptance Criteria:**

**Given** I am developing the Spring Boot backend service
**When** writing new features or refactoring
**Then** JUnit tests can be written with:
- Integration tests using @SpringBootTest for full-stack scenarios
- Unit tests using @InjectMocks for isolated component testing
- Mockito for mocking external dependencies (APIs, databases)

**Given** I am developing the React frontend application
**When** writing component tests
**Then** Vitest/Jest tests can be written with:
- Component rendering tests using Testing Library patterns
- Unit tests for utility functions and business logic
- Mock data fixtures for consistent test scenarios

**Given** I am testing scraping workflows end-to-end
**When** running E2E tests in CI/CD pipeline
**Then** Playwright tests validate:
- Full browser automation for scraping operations
- Data accuracy verification against expected values
- Error handling when sources are unavailable

---

### Story 6.10: API Contracts and Monitoring with Health Checks

As a system integrator or monitoring engineer,
I want RESTful endpoints for data queries and submissions with JSON responses, plus data pipeline health monitoring with alerting on ingestion failures,
So that external systems can integrate with the platform and operational issues are caught early.

**Acceptance Criteria:**

**Given** I am making requests to backend API endpoints
**When** calling a valid REST endpoint (e.g., GET /api/politicians/{id})
**Then** JSON responses are returned with appropriate status codes:
- 200 OK for successful queries
- 201 Created for new submissions
- 400 Bad Request for invalid input
- 403 Forbidden for unauthorized access to protected resources

**Given** I am monitoring the data pipeline health
**When** viewing the system status dashboard
**Then** real-time metrics are available:
- Number of successful scrapes in last hour/day
- Failed ingestion attempts with error counts
- Average latency per API endpoint (P50, P95, P99)

**Given** there's an ingestion failure that needs attention
**When** the monitoring system detects it
**Then** alerting triggers via configured channels:
- Slack webhook notification to #alerts channel
- Email to ops team for critical failures (>3 consecutive failures)
- Status page updated with incident details (if statuspage.io configured)

---

### Story 6.11: OWASP Security Scanning and Vulnerability Management

As a security-conscious developer or auditor,
I want automated vulnerability scanning using OWASP ZAP,
So that the platform is protected against common web vulnerabilities before deployment.

**Acceptance Criteria:**

**Given** I am preparing the application for production deployment
**When** running the security scan in CI/CD pipeline
**Then** OWASP ZAP performs:
- Automated vulnerability scanning of API endpoints
- Cross-site scripting (XSS) detection in frontend code
- SQL injection prevention checks on backend queries
- Authentication/authorization vulnerability testing

**Given** vulnerabilities are found during security scanning
**When** scan completes with findings
**Then** results are categorized by severity:
- Critical: Must fix before deployment (e.g., exposed API keys, broken auth)
- High: Fix in next sprint (e.g., XSS vectors, broken CSRF tokens)
- Medium: Track and address when feasible (e.g., outdated libraries)
- Low: Accept risk if justified (document rationale)

**Given** there are critical or high severity vulnerabilities
**When** CI pipeline completes security scan
**Then** deployment is blocked automatically until resolved
**And** remediation notes are generated with code snippets and recommendations

---

### Story 6.12: Monitoring System with Pipeline Health Alerts

As an operations engineer,
I want data pipeline health monitoring with alerting on ingestion failures,
So that I can respond quickly to scraping issues and API changes from government sources.

**Acceptance Criteria:**

**Given** the data ingestion pipeline is running
**When** a source API responds with errors or times out
**Then** metrics are recorded:
- Failed request count incremented in monitoring system (e.g., Prometheus/Grafana)
- Last successful scrape timestamp updated
- Alert condition evaluated against thresholds

**Given** failure rate exceeds configured threshold (>10% of requests failing)
**When** monitoring detects sustained degradation
**Then** PagerDuty/Slack alert fires with context:
- Source name and type of error (HTTP 429, 503, parse error)
- Duration of failure window (e.g., "last 15 minutes")
- Suggested fallback actions in alert message

**Given** I want to view historical pipeline health
**When** accessing the monitoring dashboard
**Then** time-series graphs show:
- Successful scrapes per minute over selected period
- Failed attempts with error categorization
- Source availability heatmap showing which sources are currently online/offline

---

## Epic 6 Summary

All stories for Epic 6 complete:
- ✅ Story 6.1: Mobile-Responsive Design with Touch-Friendly Controls (FR14)
- ✅ Story 6.2: Performance Optimization for Large Historical Datasets (NFR1, NFR6, NFR8)
- ✅ Story 6.3: Security & GDPR Compliance for Publicly Discolved Information (NFR3)
- ✅ Story 6.4: Infrastructure Reliability with Automated Data Ingestion Fallbacks (NFR6, NFR7)
- ✅ Story 6.5: Data Integrity Validation for Historical Datasets (NFR8)
- ✅ Story 6.6: Validation Transparency Layer with Public Feed (NFR9)
- ✅ Story 6.7: Data Migration Support for Historical Dataset Loading (Additional requirement)
- ✅ Story 6.8: Backend/Frontend Service Separation with Independent Docker Images (NFR10, NFR12, NFR13)
- ✅ Story 6.9: Testing Strategy Implementation with Multiple Frameworks (Additional requirement)
- ✅ Story 6.10: API Contracts and Monitoring with Health Checks (Additional requirements)
- ✅ Story 6.11: OWASP Security Scanning and Vulnerability Management (Supporting NFR3, NFR7)
- ✅ Story 6.12: Monitoring System with Pipeline Health Alerts (NFR6, Additional requirements)

**Coverage:** FR14 covered; All 13 NFRs (NFR1-NFR13) addressed across multiple stories
**UX Requirements Covered:** UX-DR4 (responsive design applied in Story 6.1)

---

## 🎉 ALL EPICS COMPLETE!

### Epic Summary Table

| Epic | Title | Stories | FRs | NFRs | Status |
|------|-------|---------|-----|------|--------|
| 1 | Citizen Explorer Foundation | 4 stories (1.1-1.4) | FR1-3 | - | ✅ Complete |
| 2 | Journalist Investigation Toolkit | 8 stories (2.1-2.8) | FR4-8, 18, 20, 23 | - | ✅ Complete |
| 3 | Voting Analysis & Influence Scoring | 4 stories (3.1-3.4) | FR9-10, 21, 13 | - | ✅ Complete |
| 4 | Entity Detail Pages & Relationship Timeline | 3 stories (4.1-4.3) | FR11-12 | - | ✅ Complete |
| 5 | Community Engagement System | 4 stories (5.1-5.4) | FR15-16, partially FR19 | - | ✅ Complete |
| 6 | Platform Quality & Accessibility | 12 stories (6.1-6.12) | FR14 | NFR1-13 | ✅ Complete |

### Total Stories Created: **35 stories**

All epics and stories have been created with complete acceptance criteria in Given/When/Then format!

---

